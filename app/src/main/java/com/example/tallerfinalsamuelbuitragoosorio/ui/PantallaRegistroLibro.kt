package com.example.tallerfinalsamuelbuitragoosorio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRegistroLibro(
    viewModel: BibliotecaViewModel,
    onLibroRegistrado: () -> Unit,
    onCancelar: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var copiasTexto by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Registrar libro")

        OutlinedTextField(value = titulo, onValueChange = { titulo = it },
            label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = autor, onValueChange = { autor = it },
            label = { Text("Autor") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = isbn, onValueChange = { isbn = it },
            label = { Text("ISBN") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = copiasTexto,
            onValueChange = { nuevo -> if (nuevo.all { it.isDigit() }) copiasTexto = nuevo },
            label = { Text("Copias disponibles") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let { Text(it) }

        Button(
            onClick = {
                val copias = copiasTexto.toIntOrNull() ?: -1
                viewModel.registrarLibro(titulo, autor, isbn, copias) { exito ->
                    if (exito) onLibroRegistrado()
                    else error = "Revisa los campos: todos son obligatorios y las copias deben ser válidas."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar libro") }

        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancelar")
        }
    }
}