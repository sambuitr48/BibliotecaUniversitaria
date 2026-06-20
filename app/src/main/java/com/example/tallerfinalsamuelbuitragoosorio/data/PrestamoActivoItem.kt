package com.example.tallerfinalsamuelbuitragoosorio.data

// 2.3: El ítem de la lista NO recibe las entidades completas Libro y Prestamo.
// Recibe solo los datos puntuales que va a mostrar (título, nombre del estudiante)
// más los identificadores necesarios para la acción "devolver". Esto desacopla la
// UI del modelo de datos: la pantalla no depende de campos que no usa (autor, isbn,
// código del estudiante), y el JOIN se resuelve en el DAO en una sola consulta en
// lugar de cargar dos entidades completas y cruzarlas en memoria.
data class PrestamoActivoItem(
    val prestamoId: Long,
    val libroId: Long,
    val tituloLibro: String,
    val nombreEstudiante: String
)