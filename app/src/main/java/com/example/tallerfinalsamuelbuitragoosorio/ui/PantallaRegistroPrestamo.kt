package com.example.tallerfinalsamuelbuitragoosorio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRegistroPrestamo(
    viewModel: BibliotecaViewModel,
    onPrestamoRegistrado: () -> Unit,
    onCancelar: () -> Unit
) {
    val libros by viewModel.libros.collectAsState()
    var libroSeleccionadoId by remember { mutableLongStateOf(-1L) }
    var nombre by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Registrar préstamo")

        if (libros.isEmpty()) {
            Text("No hay libros registrados. Registra un libro primero.")
        } else {
            Text("Selecciona un libro:")
            libros.forEach { libro ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = libroSeleccionadoId == libro.id,
                            onClick = { libroSeleccionadoId = libro.id }
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(libro.titulo)
                            Text("Copias disponibles: ${libro.copiasDisponibles}")
                        }
                    }
                }
            }
        }

        OutlinedTextField(value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre del estudiante") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = codigo, onValueChange = { codigo = it },
            label = { Text("Código del estudiante") }, modifier = Modifier.fillMaxWidth())

        error?.let { Text(it) }

        Button(
            onClick = {
                if (libroSeleccionadoId == -1L) {
                    error = "Selecciona un libro."
                    return@Button
                }
                viewModel.registrarPrestamo(libroSeleccionadoId, nombre, codigo) { exito ->
                    // 2.4: si el registro falla, es porque el libro tenía 0 copias
                    // (o faltan datos). El rechazo viene del chequeo atómico en el DAO.
                    if (exito) onPrestamoRegistrado()
                    else error = "No se pudo registrar: el libro no tiene copias disponibles o faltan datos."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrar préstamo") }

        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancelar")
        }
    }
}