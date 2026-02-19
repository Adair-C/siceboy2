package com.example.siceboy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.siceboy.data.local.pojos.AlumnoPerfil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    loading: Boolean,
    error: String?,
    perfil: AlumnoPerfil?,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver al menú")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                loading && perfil == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                error != null && perfil == null -> Text("Error: $error", Modifier.align(Alignment.Center))
                perfil != null -> {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Encabezado principal
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(perfil.nombre, style = MaterialTheme.typography.headlineSmall)
                                Text("Matrícula: ${perfil.matricula}", style = MaterialTheme.typography.bodyMedium)
                                Text(perfil.carrera, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text("Especialidad: ${perfil.especialidad}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        // 2. Alerta de Adeudo (Solo si tiene adeudo)
                        if (perfil.adeudo) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Tienes un adeudo", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                        Text(perfil.adeudoDescripcion, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        // 3. Información Académica Detallada (Usando tus campos de créditos y lineamiento)
                        InfoCard("Progreso Académico", listOf(
                            "Semestre Actual" to "${perfil.semActual}°",
                            "Estatus" to perfil.estatus,
                            "Créditos Acumulados" to perfil.cdtosAcumulados.toString(),
                            "Créditos en Curso" to perfil.cdtosActuales.toString(),
                            "Lineamiento" to perfil.lineamiento.toString(),
                            "Modalidad Educativa" to perfil.modEducativo.toString()
                        ))

                        // 4. Reinscripción e Inscrito
                        InfoCard("Reinscripción", listOf(
                            "Fecha de Reinscripción" to perfil.fechaReins,
                            "Estado de Inscripción" to if (perfil.inscrito) "Inscrito ✅" else "No Inscrito ❌"
                        ))
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(titulo: String, datos: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            datos.forEach { (label, value) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    }
}