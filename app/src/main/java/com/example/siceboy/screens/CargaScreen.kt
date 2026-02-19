package com.example.siceboy.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.siceboy.data.local.pojos.CargaEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CargaScreen(
    materias: List<CargaEntity>,
    loading: Boolean,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carga Académica") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        if (loading && materias.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(materias) { materia ->
                    CargaItem(materia)
                }
            }
        }
    }
}

@Composable
fun CargaItem(materia: CargaEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(materia.materia, style = MaterialTheme.typography.titleMedium)
            Text(materia.docente, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            Spacer(modifier = Modifier.height(8.dp))

            // Fila de Horarios
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lu: ${materia.lunes} | Ma: ${materia.martes} | Mi: ${materia.miercoles} | Ju: ${materia.jueves} | Vi: ${materia.viernes}",
                    style = MaterialTheme.typography.labelSmall)
            }
            Text("Créditos: ${materia.creditos}", style = MaterialTheme.typography.labelMedium)
        }
    }
}