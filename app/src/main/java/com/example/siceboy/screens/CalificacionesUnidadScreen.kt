package com.example.siceboy.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalificacionesUnidadScreen(
    calificaciones: List<CalificacionUnidadEntity>,
    loading: Boolean,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calificaciones Unidades") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        if (loading && calificaciones.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(calificaciones) { calif ->
                    UnidadItem(calif)
                }
            }
        }
    }
}

@Composable
fun UnidadItem(calif: CalificacionUnidadEntity) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(calif.materia, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // Fila de unidades (Scrollable para que quepan todas)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                UnidadBadge("U1", calif.unidad1)
                UnidadBadge("U2", calif.unidad2)
                UnidadBadge("U3", calif.unidad3)
                UnidadBadge("U4", calif.unidad4)
                UnidadBadge("U5", calif.unidad5)
                UnidadBadge("U6", calif.unidad6)
                UnidadBadge("U7", calif.unidad7)
                UnidadBadge("PROM", calif.promedio, isPromedio = true)
            }
        }
    }
}

@Composable
fun UnidadBadge(label: String, nota: String, isPromedio: Boolean = false) {
    Surface(
        color = if (isPromedio) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(if (nota.isBlank()) "-" else nota, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}