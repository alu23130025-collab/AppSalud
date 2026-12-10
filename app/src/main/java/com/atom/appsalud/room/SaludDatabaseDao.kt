package com.atom.appsalud.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.atom.appsalud.model.SaludRecord
import kotlinx.coroutines.flow.Flow

/**
 * Objeto de acceso a datos (DAO) para las operaciones CRUD sobre los registros de salud.
 */
@Dao
interface SaludDatabaseDao {

    @Query("SELECT * FROM salud_registros ORDER BY fecha DESC, id DESC")
    fun getRegistros(): Flow<List<SaludRecord>>

    @Query("SELECT * FROM salud_registros WHERE id = :id")
    fun getRegistroById(id: Long): Flow<SaludRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(registro: SaludRecord)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(registro: SaludRecord)

    @Delete
    suspend fun delete(registro: SaludRecord)
}
