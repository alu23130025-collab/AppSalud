package com.atom.appsalud.state

import com.atom.appsalud.model.SaludRecord

/**
 * Resumen calculado para el Dashboard principal a partir de todos los registros en Room.
 */
data class DashboardSummary(
    val totalRegistros: Int = 0,
    val registrosUltimoMes: Int = 0,
    val promedioAzucar: Double = 0.0,
    val promedioSistolica: Double = 0.0,
    val promedioDiastolica: Double = 0.0,
    val promedioOxigenacion: Double = 0.0,
    val ultimoRegistro: SaludRecord? = null,
    val tendenciaReciente: List<SaludRecord> = emptyList()
)

/**
 * Estado reactivo del formulario compartido por AddView y EditView.
 */
data class SaludFormState(
    val id: Long = 0L,
    val fecha: Long = System.currentTimeMillis(),
    val presionSistolica: String = "",
    val presionDiastolica: String = "",
    val azucar: String = "",
    val oxigenacion: String = "",
    val errorSistolica: String? = null,
    val errorDiastolica: String? = null,
    val errorAzucar: String? = null,
    val errorOxigenacion: String? = null,
    val isLoaded: Boolean = false
)
