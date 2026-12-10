package com.atom.appsalud.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atom.appsalud.model.SaludRecord
import com.atom.appsalud.repository.SaludRepository
import com.atom.appsalud.state.SaludFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * ViewModel dedicado al estado y validación de los formularios de Agregar y Editar registro.
 */
@HiltViewModel
class FormViewModel @Inject constructor(
    private val repository: SaludRepository
) : ViewModel() {

    var state by mutableStateOf(SaludFormState())
        private set

    fun resetForm() {
        state = SaludFormState(
            fecha = System.currentTimeMillis(),
            isLoaded = true
        )
    }

    fun loadRegistroById(id: Long) {
        state = SaludFormState(id = id, isLoaded = false)
        viewModelScope.launch(Dispatchers.IO) {
            val record = repository.getRegistroById(id).firstOrNull()
            withContext(Dispatchers.Main) {
                if (record != null) {
                    val azucarTexto = if (record.azucar % 1.0 == 0.0) {
                        record.azucar.toInt().toString()
                    } else {
                        record.azucar.toString()
                    }
                    state = SaludFormState(
                        id = record.id,
                        fecha = record.fecha,
                        presionSistolica = record.presionSistolica.toString(),
                        presionDiastolica = record.presionDiastolica.toString(),
                        azucar = azucarTexto,
                        oxigenacion = record.oxigenacion.toString(),
                        isLoaded = true
                    )
                }
            }
        }
    }

    fun onFechaChange(nuevaFecha: Long) {
        state = state.copy(fecha = nuevaFecha)
    }

    fun onSistolicaChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(3)
        state = state.copy(presionSistolica = filtered, errorSistolica = null)
    }

    fun onDiastolicaChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(3)
        state = state.copy(presionDiastolica = filtered, errorDiastolica = null)
    }

    fun onOxigenacionChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(3)
        state = state.copy(oxigenacion = filtered, errorOxigenacion = null)
    }

    fun onAzucarChange(value: String) {
        val clean = value.replace(',', '.')
        if (clean.count { it == '.' } <= 1 && clean.all { it.isDigit() || it == '.' } && clean.length <= 6) {
            state = state.copy(azucar = clean, errorAzucar = null)
        }
    }

    /**
     * Valida todos los campos del formulario y devuelve un [SaludRecord] listo para guardar,
     * o null si existen errores de validación.
     */
    fun validateAndBuildRecord(): SaludRecord? {
        val sistolica = state.presionSistolica.toIntOrNull()
        val diastolica = state.presionDiastolica.toIntOrNull()
        val oxigenacion = state.oxigenacion.toIntOrNull()
        val azucar = state.azucar.toDoubleOrNull()

        var errorSistolica: String? = null
        var errorDiastolica: String? = null
        var errorOxigenacion: String? = null
        var errorAzucar: String? = null

        if (sistolica == null || sistolica !in 50..260) {
            errorSistolica = "Ingresa un valor entre 50 y 260"
        }
        if (diastolica == null || diastolica !in 30..160) {
            errorDiastolica = "Ingresa un valor entre 30 y 160"
        } else if (sistolica != null && diastolica >= sistolica) {
            errorDiastolica = "Debe ser menor que la sistólica"
        }
        if (oxigenacion == null || oxigenacion !in 50..100) {
            errorOxigenacion = "Ingresa un valor entre 50% y 100%"
        }
        if (azucar == null || azucar < 20.0 || azucar > 600.0) {
            errorAzucar = "Ingresa un valor entre 20 y 600 mg/dL"
        }

        state = state.copy(
            errorSistolica = errorSistolica,
            errorDiastolica = errorDiastolica,
            errorOxigenacion = errorOxigenacion,
            errorAzucar = errorAzucar
        )

        if (errorSistolica != null || errorDiastolica != null ||
            errorOxigenacion != null || errorAzucar != null
        ) {
            return null
        }

        return SaludRecord(
            id = state.id,
            fecha = state.fecha,
            presionSistolica = sistolica!!,
            presionDiastolica = diastolica!!,
            azucar = azucar!!,
            oxigenacion = oxigenacion!!
        )
    }
}
