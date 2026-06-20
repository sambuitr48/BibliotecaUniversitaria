package com.example.tallerfinalsamuelbuitragoosorio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BibliotecaDao {

    // --- Libros ---

    @Insert
    suspend fun insertarLibro(libro: Libro): Long

    @Query("SELECT * FROM libros WHERE id = :libroId")
    suspend fun obtenerLibro(libroId: Long): Libro?

    // --- Préstamos ---

    @Insert
    suspend fun insertarPrestamo(prestamo: Prestamo): Long

    // 1.4: el filtrado de activos se resuelve con WHERE en SQL, no trayendo todo
    // y filtrando en Kotlin. La BD devuelve solo lo que se muestra.
    // 2.3: se proyecta directamente al modelo que la UI necesita mediante el JOIN,
    // evitando cargar entidades completas.
    @Query(
        """
        SELECT p.id AS prestamoId,
               p.libroId AS libroId,
               l.titulo AS tituloLibro,
               p.nombreEstudiante AS nombreEstudiante
        FROM prestamos p
        INNER JOIN libros l ON l.id = p.libroId
        WHERE p.devuelto = 0
        ORDER BY p.id DESC
        """
    )
    fun obtenerPrestamosActivos(): Flow<List<PrestamoActivoItem>>

    @Query("UPDATE prestamos SET devuelto = 1 WHERE id = :prestamoId")
    suspend fun marcarComoDevuelto(prestamoId: Long)

    @Query("UPDATE libros SET copiasDisponibles = copiasDisponibles + 1 WHERE id = :libroId")
    suspend fun aumentarCopia(libroId: Long)

    @Query("UPDATE libros SET copiasDisponibles = copiasDisponibles - 1 WHERE id = :libroId AND copiasDisponibles > 0")
    suspend fun disminuirCopiaSiDisponible(libroId: Long): Int

    // 2.2 + 1.2: la atomicidad de "devolver libro" vive en el DAO mediante @Transaction.
    // Las dos escrituras (marcar devuelto + sumar copia) ocurren juntas o ninguna.
    // El ViewModel orquesta cuándo llamar a esto; el DAO garantiza que sea atómico.
    @Transaction
    suspend fun devolverLibro(prestamoId: Long, libroId: Long) {
        marcarComoDevuelto(prestamoId)
        aumentarCopia(libroId)
    }

    // 2.4: la validación de "0 copias" se ejecuta atómicamente con la inserción.
    // disminuirCopiaSiDisponible solo afecta filas si copiasDisponibles > 0;
    // si devuelve 0 filas, no hay copias y no se inserta el préstamo.
    // Esto cierra la condición de carrera que existiría si solo se validara en el ViewModel.
    @Transaction
    suspend fun registrarPrestamoSiHayCopias(prestamo: Prestamo): Boolean {
        val filasAfectadas = disminuirCopiaSiDisponible(prestamo.libroId)
        if (filasAfectadas == 0) return false
        insertarPrestamo(prestamo)
        return true
    }

    @Query("SELECT * FROM libros ORDER BY titulo ASC")
    fun obtenerLibros(): Flow<List<Libro>>
}