package com.example.tallerfinalsamuelbuitragoosorio.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Dos tablas (1.1): el préstamo no duplica los datos del libro, solo lo referencia
// por libroId. La FK garantiza integridad referencial y el índice evita escaneos
// completos al consultar préstamos por libro.
@Entity(
    tableName = "prestamos",
    foreignKeys = [
        ForeignKey(
            entity = Libro::class,
            parentColumns = ["id"],
            childColumns = ["libroId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("libroId")]
)
data class Prestamo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val libroId: Long,
    val nombreEstudiante: String,
    val codigoEstudiante: String,
    val devuelto: Boolean = false
)