package com.atom.appsalud.datastore

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Administra la preferencia local que indica si el usuario ya completó el Onboarding.
 * - Primera apertura: devuelve false -> muestra Onboarding.
 * - Aperturas posteriores: devuelve true -> muestra Splash Screen y entra a Home.
 */
class StoreOnboarding(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _onboardingCompleted = MutableStateFlow(isOnboardingCompleted())
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
        _onboardingCompleted.value = completed
    }

    companion object {
        private const val PREFS_NAME = "app_salud_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
