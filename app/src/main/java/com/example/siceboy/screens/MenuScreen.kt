package com.example.siceboy.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    nombreAlumno: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SICE Dashboard") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bienvenida personalizada
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "Bienvenido,",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = nombreAlumno,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Listado de opciones del Menú
            MenuCard(
                titulo = "Mi Perfil",
                subtitulo = "Datos personales y estatus académico",
                onClick = { onNavigate("perfil") }
            )

            MenuCard(
                titulo = "Kardex",
                subtitulo = "Historial académico completo",
                onClick = { onNavigate("kardex") }
            )

            MenuCard(
                titulo = "Carga Académica",
                subtitulo = "Materias, horarios y docentes",
                onClick = { onNavigate("carga") }
            )

            MenuCard(
                titulo = "Calificaciones Unidades",
                subtitulo = "Seguimiento parcial del semestre",
                onClick = { onNavigate("calificaciones") }
            )

            MenuCard(
                titulo = "Calificaciones Finales",
                subtitulo = "Resultados finales y acreditación",
                onClick = { onNavigate("finales") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de cerrar sesión al final para mayor accesibilidad
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Cerrar Sesión")
            }
        }
    }
}

@Composable
private fun MenuCard(
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}