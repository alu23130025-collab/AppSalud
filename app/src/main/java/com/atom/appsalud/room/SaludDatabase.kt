package com.atom.appsalud.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.atom.appsalud.model.SaludRecord

/**
 * Definición de la base de datos local Room para App Salud.
 */
@Database(
    entities = [SaludRecord::class],
    version = 1,
    exportSchema = false
)
abstract class SaludDatabase : RoomDatabase() {
    abstract fun saludDao(): SaludDatabaseDao
}
