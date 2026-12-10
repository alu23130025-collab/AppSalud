package com.atom.appsalud.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.appsalud.datastore.StoreOnboarding
import com.atom.appsalud.model.SaludRecord
import com.atom.appsalud.repository.SaludRepository
import com.atom.appsalud.state.DashboardSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel principal encargado de gestionar los registros de salud,
 * calcular las métricas del Dashboard y controlar el estado del Onboarding.
 */
@HiltViewModel
class SaludViewModel @Inject constructor(
    private val repository: SaludRepository,
    private val storeOnboarding: StoreOnboarding
) : ViewModel() {

    private val _registrosList = MutableStateFlow<List<SaludRecord>>(emptyList())
    val registrosList: StateFlow<List<SaludRecord>> = _registrosList.asStateFlow()

    private val _dashboardSummary = MutableStateFlow(DashboardSummary())
    val dashboardSummary: StateFlow<DashboardSummary> = _dashboardSummary.asStateFlow()

    val onboardingCompleted: StateFlow<Boolean> = storeOnboarding.onboardingCompleted

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllRegistros().collect { items ->
                _registrosList.value = items
                _dashboardSummary.value = calcularResumen(items)
            }
        }
    }

    fun isOnboardingCompleted(): Boolean = storeOnboarding.isOnboardingCompleted()

    fun completeOnboarding() {
        storeOnboarding.setOnboardingCompleted(true)
    }

    fun addRegistro(registro: SaludRecord) = viewModelScope.launch(Dispatchers.IO) {
        repository.addRegistro(registro)
    }

    fun updateRegistro(registro: SaludRecord) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateRegistro(registro)
    }

    fun deleteRegistro(registro: SaludRecord) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteRegistro(registro)
    }

    private fun calcularResumen(items: List<SaludRecord>): DashboardSummary {
        if (items.isEmpty()) return DashboardSummary()

        val haceUnMes = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -30)
        }.timeInMillis

        val delUltimoMes = items.filter { it.fecha >= haceUnMes }
        // Tomamos hasta los últimos 7 registros en orden cronológico ascendente para la gráfica
        val tendencia = items
            .sortedWith(compareBy<SaludRecord> { it.fecha }.thenBy { it.id })
            .takeLast(7)

        return DashboardSummary(
            totalRegistros = items.size,
            registrosUltimoMes = delUltimoMes.size,
            promedioAzucar = items.map { it.azucar }.average(),
            promedioSistolica = items.map { it.presionSistolica }.average(),
            promedioDiastolica = items.map { it.presionDiastolica }.average(),
            promedioOxigenacion = items.map { it.oxigenacion }.average(),
            ultimoRegistro = items.firstOrNull(),
            tendenciaReciente = tendencia
        )
    }
}
