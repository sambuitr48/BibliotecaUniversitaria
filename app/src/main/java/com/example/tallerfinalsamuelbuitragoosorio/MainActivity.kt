package com.example.tallerfinalsamuelbuitragoosorio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tallerfinalsamuelbuitragoosorio.ui.BibliotecaViewModel
import com.example.tallerfinalsamuelbuitragoosorio.ui.PantallaPrincipal
import com.example.tallerfinalsamuelbuitragoosorio.ui.PantallaRegistroLibro
import com.example.tallerfinalsamuelbuitragoosorio.ui.PantallaRegistroPrestamo

// Navegación por estado: para tres pantallas sin back stack complejo ni deep links,
// un enum + estado es suficiente y evita la complejidad de Navigation Compose.
private enum class Pantalla { PRINCIPAL, REGISTRAR_LIBRO, REGISTRAR_PRESTAMO }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppBiblioteca()
            }
        }
    }
}

@Composable
private fun AppBiblioteca() {
    val viewModel: BibliotecaViewModel = viewModel(factory = BibliotecaViewModel.Factory)
    var pantalla by remember { mutableStateOf(Pantalla.PRINCIPAL) }

    Scaffold { padding ->
        val modifier = Modifier.padding(padding)
        when (pantalla) {
            Pantalla.PRINCIPAL -> androidx.compose.foundation.layout.Box(modifier) {
                PantallaPrincipal(
                    viewModel = viewModel,
                    onRegistrarLibro = { pantalla = Pantalla.REGISTRAR_LIBRO },
                    onRegistrarPrestamo = { pantalla = Pantalla.REGISTRAR_PRESTAMO }
                )
            }
            Pantalla.REGISTRAR_LIBRO -> androidx.compose.foundation.layout.Box(modifier) {
                PantallaRegistroLibro(
                    viewModel = viewModel,
                    onLibroRegistrado = { pantalla = Pantalla.PRINCIPAL },
                    onCancelar = { pantalla = Pantalla.PRINCIPAL }
                )
            }
            Pantalla.REGISTRAR_PRESTAMO -> androidx.compose.foundation.layout.Box(modifier) {
                PantallaRegistroPrestamo(
                    viewModel = viewModel,
                    onPrestamoRegistrado = { pantalla = Pantalla.PRINCIPAL },
                    onCancelar = { pantalla = Pantalla.PRINCIPAL }
                )
            }
        }
    }
}