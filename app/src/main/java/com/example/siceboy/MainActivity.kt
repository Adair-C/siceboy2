package com.example.siceboy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.siceboy.data.local.SiceboyApp
import com.example.siceboy.screens.CalificacionFinalScreen
import com.example.siceboy.screens.CalificacionesUnidadScreen
import com.example.siceboy.screens.CargaScreen
import com.example.siceboy.screens.KardexScreen
import com.example.siceboy.screens.MenuScreen
import com.example.siceboy.ui.screens.*
import com.example.siceboy.ui.theme.AppViewModelFactory
import com.example.siceboy.viewmodels.*
import kotlinx.coroutines.flow.firstOrNull

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppNav()
            }
        }
    }
}

@Composable
private fun AppNav() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as SiceboyApp
    val factory = remember { AppViewModelFactory(app.repository) }

    var isLoadingSession by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf("login") }

    // Auto-Login Check
    LaunchedEffect(Unit) {
        try {
            // Usamos firstOrNull para no quedarnos pegados esperando el Flow
            val perfilResult = app.repository.getPerfil().firstOrNull()

            if (perfilResult?.isSuccess == true) {
                val datos = perfilResult.getOrNull()
                if (datos != null) {
                    startDestination = "menu"
                }
            }
        } catch (e: Exception) {
            // Si falla la base de datos, simplemente mandamos a login
            startDestination = "login"
        } finally {
            isLoadingSession = false
        }
    }

    if (isLoadingSession) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(navController = nav, startDestination = startDestination) {

            // --- LOGIN ---
            composable("login") {
                val vm: AuthViewModel = viewModel(factory = factory)
                val st by vm.state.collectAsStateWithLifecycle()

                LaunchedEffect(st.loggedIn) {
                    if (st.loggedIn) {
                        nav.navigate("menu") { popUpTo("login") { inclusive = true } }
                    }
                }

                LoginScreen(
                    loading = st.loading,
                    error = st.error,
                    onLogin = { m, p -> vm.login(m, p) }
                )
            }

            // --- MENÚ PRINCIPAL ---
            composable("menu") {
                val vm: PerfilViewModel = viewModel(factory = factory)
                val st by vm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { vm.cargarPerfil() }

                MenuScreen(
                    nombreAlumno = st.perfil?.nombre ?: "Alumno",
                    onNavigate = { ruta -> nav.navigate(ruta) },
                    onLogout = {
                        vm.cerrarSesion {
                            nav.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            // --- PERFIL ---
            composable("perfil") {
                val vm: PerfilViewModel = viewModel(factory = factory)
                val st by vm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { vm.cargarPerfil() }

                PerfilScreen(
                    loading = st.loading,
                    error = st.error,
                    perfil = st.perfil,
                    onBack = { nav.popBackStack() }
                )
            }

            // --- KARDEX ---
            composable("kardex") {
                val pvm: PerfilViewModel = viewModel(factory = factory)
                val pst by pvm.state.collectAsStateWithLifecycle()
                val kvm: KardexViewModel = viewModel(factory = factory)
                val kst by kvm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { pvm.cargarPerfil() }

                // Necesitamos el lineamiento del perfil para cargar el Kardex
                LaunchedEffect(pst.perfil) {
                    pst.perfil?.let { kvm.cargarKardex(it.lineamiento) }
                }

                KardexScreen(
                    materias = kst.materias,
                    loading = kst.loading,
                    onBack = { nav.popBackStack() }
                )
            }

            // --- CARGA ACADÉMICA ---
            composable("carga") {
                val vm: CargaViewModel = viewModel(factory = factory)
                val st by vm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { vm.cargarCarga() }

                CargaScreen(
                    materias = st.materias,
                    loading = st.loading,
                    onBack = { nav.popBackStack() }
                )
            }

            // --- CALIFICACIONES (UNIDADES Y FINALES) ---
            composable("calificaciones") {
                val pvm: PerfilViewModel = viewModel(factory = factory)
                val pst by pvm.state.collectAsStateWithLifecycle()
                val cvm: CalificacionesViewModel = viewModel(factory = factory)
                val cst by cvm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { pvm.cargarPerfil() }

                LaunchedEffect(pst.perfil) {
                    pst.perfil?.let { cvm.cargarCalificaciones(it.modEducativo) }
                }

                // Aquí puedes decidir si mostrar una o ambas,
                // o usar un TabRow para alternar entre CalificacionesUnidadScreen y CalificacionFinalScreen
                CalificacionesUnidadScreen(
                    calificaciones = cst.unidades,
                    loading = cst.loading,
                    onBack = { nav.popBackStack() }
                )
            }

            // Si deseas la de Finales por separado en el menú, añade otra ruta aquí
            composable("finales") {
                val pvm: PerfilViewModel = viewModel(factory = factory)
                val pst by pvm.state.collectAsStateWithLifecycle()
                val cvm: CalificacionesViewModel = viewModel(factory = factory)
                val cst by cvm.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { pvm.cargarPerfil() }

                LaunchedEffect(pst.perfil) {
                    pst.perfil?.let { cvm.cargarCalificaciones(it.modEducativo) }
                }

                CalificacionFinalScreen(
                    finales = cst.finales,
                    loading = cst.loading,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}