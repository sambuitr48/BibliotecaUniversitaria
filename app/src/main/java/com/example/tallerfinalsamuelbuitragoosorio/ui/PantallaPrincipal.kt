package com.example.tallerfinalsamuelbuitragoosorio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tallerfinalsamuelbuitragoosorio.data.PrestamoActivoItem

@Composable
fun PantallaPrincipal(
    viewModel: BibliotecaViewModel,
    onRegistrarLibro: () -> Unit,
    onRegistrarPrestamo: () -> Unit
) {
    val prestamos by viewModel.prestamosActivos.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onRegistrarLibro, modifier = Modifier.weight(1f)) {
                Text("Registrar libro")
            }
            Button(onClick = onRegistrarPrestamo, modifier = Modifier.weight(1f)) {
                Text("Registrar préstamo")
            }
        }

        Text(
            "Préstamos activos",
            modifier = Modifier.padding(vertical = 12.dp),
            style = MaterialTheme.typography.titleMedium
        )

        if (prestamos.isEmpty()) {
            Text("No hay préstamos activos.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = prestamos, key = { it.prestamoId }) { item ->
                    PrestamoActivoCard(item = item, onDevolver = { viewModel.devolverLibro(item) })
                }
            }
        }
    }
}

@Composable
private fun PrestamoActivoCard(
    item: PrestamoActivoItem,
    onDevolver: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.padding(end = 12.dp)) {
                Text(text = item.tituloLibro, style = MaterialTheme.typography.titleMedium)
                Text(text = item.nombreEstudiante, style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedButton(onClick = onDevolver) { Text("Marcar como devuelto") }
        }
    }
}