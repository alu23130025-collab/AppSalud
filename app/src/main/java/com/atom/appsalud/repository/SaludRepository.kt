package com.atom.appsalud.repository

import com.atom.appsalud.model.SaludRecord
import com.atom.appsalud.room.SaludDatabaseDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Repositorio que centraliza el acceso a la base de datos Room.
 * Desacopla los ViewModels de la fuente de datos y ejecuta las consultas en Dispatchers.IO.
 */
class SaludRepository @Inject constructor(
    private val saludDatabaseDao: SaludDatabaseDao
) {
    suspend fun addRegistro(registro: SaludRecord) =
        saludDatabaseDao.insert(registro)

    suspend fun updateRegistro(registro: SaludRecord) =
        saludDatabaseDao.update(registro)

    suspend fun deleteRegistro(registro: SaludRecord) =
        saludDatabaseDao.delete(registro)

    fun getAllRegistros(): Flow<List<SaludRecord>> =
        saludDatabaseDao.getRegistros().flowOn(Dispatchers.IO)

    fun getRegistroById(id: Long): Flow<SaludRecord?> =
        saludDatabaseDao.getRegistroById(id).flowOn(Dispatchers.IO)
}
