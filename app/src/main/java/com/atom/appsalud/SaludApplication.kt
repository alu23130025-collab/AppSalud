package com.atom.appsalud

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación habilitado para inyección de dependencias con Dagger Hilt.
 */
@HiltAndroidApp
class SaludApplication : Application()
