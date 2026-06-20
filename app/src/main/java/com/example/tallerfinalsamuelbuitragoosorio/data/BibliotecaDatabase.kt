package com.example.tallerfinalsamuelbuitragoosorio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Libro::class, Prestamo::class],
    version = 1,
    exportSchema = false
)
abstract class BibliotecaDatabase : RoomDatabase() {

    abstract fun bibliotecaDao(): BibliotecaDao

    companion object {
        @Volatile
        private var INSTANCE: BibliotecaDatabase? = null

        fun obtenerInstancia(context: Context): BibliotecaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    BibliotecaDatabase::class.java,
                    "biblioteca.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}