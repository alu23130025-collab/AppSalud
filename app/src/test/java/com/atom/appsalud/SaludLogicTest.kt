package com.atom.appsalud

import com.atom.appsalud.components.HealthStatusLevel
import com.atom.appsalud.components.evaluarAzucar
import com.atom.appsalud.components.evaluarOxigenacion
import com.atom.appsalud.components.evaluarPresion
import com.atom.appsalud.components.formatAzucar
import org.junit.Assert.assertEquals
import org.junit.Test

class SaludLogicTest {

    @Test
    fun evaluarAzucar_clasificaRangosCorrectamente() {
        assertEquals(HealthStatusLevel.OPTIMAL, evaluarAzucar(90.0).second)
        assertEquals(HealthStatusLevel.WARNING, evaluarAzucar(115.0).second)
        assertEquals(HealthStatusLevel.ALERT, evaluarAzucar(160.0).second)
        assertEquals(HealthStatusLevel.ALERT, evaluarAzucar(60.0).second)
    }

    @Test
    fun evaluarPresion_clasificaRangosCorrectamente() {
        assertEquals(HealthStatusLevel.OPTIMAL, evaluarPresion(118.0, 76.0).second)
        assertEquals(HealthStatusLevel.WARNING, evaluarPresion(130.0, 84.0).second)
        assertEquals(HealthStatusLevel.ALERT, evaluarPresion(150.0, 95.0).second)
    }

    @Test
    fun evaluarOxigenacion_clasificaRangosCorrectamente() {
        assertEquals(HealthStatusLevel.OPTIMAL, evaluarOxigenacion(98.0).second)
        assertEquals(HealthStatusLevel.WARNING, evaluarOxigenacion(92.0).second)
        assertEquals(HealthStatusLevel.ALERT, evaluarOxigenacion(87.0).second)
    }

    @Test
    fun formatAzucar_formateaEnterosYDecimales() {
        assertEquals("95", formatAzucar(95.0))
        assertEquals("102.5", formatAzucar(102.5))
    }
}
