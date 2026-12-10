package com.atom.appsalud.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa un registro diario de indicadores de salud.
 *
 * - [fecha]: Marca de tiempo en milisegundos correspondiente al día del registro.
 * - [presionSistolica] / [presionDiastolica]: Presión arterial en mmHg (ej. 120/80).
 * - [azucar]: Nivel de azúcar en sangre (glucosa / diabetes) en mg/dL.
 * - [oxigenacion]: Porcentaje de saturación de oxígeno en sangre (SpO2, 0-100%).
 */
@Entity(tableName = "salud_registros")
data class SaludRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "fecha")
    val fecha: Long,
    @ColumnInfo(name = "presion_sistolica")
    val presionSistolica: Int,
    @ColumnInfo(name = "presion_diastolica")
    val presionDiastolica: Int,
    @ColumnInfo(name = "azucar")
    val azucar: Double,
    @ColumnInfo(name = "oxigenacion")
    val oxigenacion: Int
)
