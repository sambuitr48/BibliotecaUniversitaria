package com.example.tallerfinalsamuelbuitragoosorio.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tallerfinalsamuelbuitragoosorio.data.BibliotecaDatabase
import com.example.tallerfinalsamuelbuitragoosorio.data.Libro
import com.example.tallerfinalsamuelbuitragoosorio.data.Prestamo
import com.example.tallerfinalsamuelbuitragoosorio.data.PrestamoActivoItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BibliotecaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = BibliotecaDatabase.obtenerInstancia(application).bibliotecaDao()

    // 1.5: la consulta se expone una sola vez desde el ViewModel como StateFlow.
    // Sobrevive a recomposiciones y a cambios de configuración; la UI solo reacciona.
    val prestamosActivos: StateFlow<List<PrestamoActivoItem>> =
        dao.obtenerPrestamosActivos()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val libros: StateFlow<List<Libro>> =
        dao.obtenerLibros()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Registro de libro. El título, autor e ISBN no deben venir vacíos; esa validación
    // de forma vive en el ViewModel porque es una regla sobre los datos, no de la View.
    fun registrarLibro(
        titulo: String,
        autor: String,
        isbn: String,
        copias: Int,
        onResultado: (exito: Boolean) -> Unit
    ) {
        if (titulo.isBlank() || autor.isBlank() || isbn.isBlank() || copias < 0) {
            onResultado(false)
            return
        }
        viewModelScope.launch {
            dao.insertarLibro(
                Libro(titulo = titulo.trim(), autor = autor.trim(), isbn = isbn.trim(), copiasDisponibles = copias)
            )
            onResultado(true)
        }
    }

    // 2.2 + 1.2: el ViewModel orquesta; la atomicidad de las dos escrituras vive en el
    // @Transaction del DAO.
    fun devolverLibro(item: PrestamoActivoItem) {
        viewModelScope.launch {
            dao.devolverLibro(item.prestamoId, item.libroId)
        }
    }

    // 2.4: la validación "no prestar con 0 copias" se decide en el ViewModel, pero el
    // chequeo atómico final baja al DAO (registrarPrestamoSiHayCopias) para cerrar la
    // condición de carrera. El ViewModel decide qué hacer ante el fallo: avisar a la UI.
    fun registrarPrestamo(
        libroId: Long,
        nombreEstudiante: String,
        codigoEstudiante: String,
        onResultado: (exito: Boolean) -> Unit
    ) {
        if (nombreEstudiante.isBlank() || codigoEstudiante.isBlank()) {
            onResultado(false)
            return
        }
        viewModelScope.launch {
            val prestamo = Prestamo(
                libroId = libroId,
                nombreEstudiante = nombreEstudiante.trim(),
                codigoEstudiante = codigoEstudiante.trim()
            )
            onResultado(dao.registrarPrestamoSiHayCopias(prestamo))
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                BibliotecaViewModel(app)
            }
        }
    }
}