package com.atom.appsalud.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atom.appsalud.model.SaludRecord
import com.atom.appsalud.state.SaludFormState
import com.atom.appsalud.ui.theme.GlucoseAccent
import com.atom.appsalud.ui.theme.GlucoseSoftBg
import com.atom.appsalud.ui.theme.OutlineLight
import com.atom.appsalud.ui.theme.OxygenAccent
import com.atom.appsalud.ui.theme.OxygenSoftBg
import com.atom.appsalud.ui.theme.PressureAccent
import com.atom.appsalud.ui.theme.PressureSoftBg
import com.atom.appsalud.ui.theme.StatusAlert
import com.atom.appsalud.ui.theme.StatusAlertBg
import com.atom.appsalud.ui.theme.StatusOptimal
import com.atom.appsalud.ui.theme.StatusOptimalBg
import com.atom.appsalud.ui.theme.StatusWarning
import com.atom.appsalud.ui.theme.StatusWarningBg
import com.atom.appsalud.ui.theme.SurfaceWhite
import com.atom.appsalud.ui.theme.TealContainer
import com.atom.appsalud.ui.theme.TealPrimary
import com.atom.appsalud.ui.theme.TextPrimary
import com.atom.appsalud.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class HealthStatusLevel {
    OPTIMAL, WARNING, ALERT
}

fun formatFechaLarga(timestamp: Long): String {
    val sdf = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-MX"))
    return sdf.format(Date(timestamp))
}

fun formatFechaCorta(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM", Locale.forLanguageTag("es-MX"))
    return sdf.format(Date(timestamp))
}

fun formatAzucar(valor: Double): String {
    return if (valor % 1.0 == 0.0) {
        valor.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", valor)
    }
}

fun evaluarAzucar(valor: Double): Pair<String, HealthStatusLevel> = when {
    valor in 70.0..100.0 -> "Óptimo" to HealthStatusLevel.OPTIMAL
    valor in 100.1..125.0 -> "Moderado" to HealthStatusLevel.WARNING
    else -> "Atención" to HealthStatusLevel.ALERT
}

fun evaluarPresion(sistolica: Double, diastolica: Double): Pair<String, HealthStatusLevel> = when {
    sistolica < 120.0 && diastolica < 80.0 -> "Óptima" to HealthStatusLevel.OPTIMAL
    sistolica < 140.0 && diastolica < 90.0 -> "Elevada" to HealthStatusLevel.WARNING
    else -> "Atención" to HealthStatusLevel.ALERT
}

fun evaluarOxigenacion(valor: Double): Pair<String, HealthStatusLevel> = when {
    valor >= 95.0 -> "Óptima" to HealthStatusLevel.OPTIMAL
    valor >= 90.0 -> "Moderada" to HealthStatusLevel.WARNING
    else -> "Baja" to HealthStatusLevel.ALERT
}

/**
 * Convierte los milisegundos UTC devueltos por DatePicker a mediodía en zona horaria local
 * para evitar desfases de un día.
 */
fun utcDatePickerMillisToLocalNoon(utcMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
    }
    return Calendar.getInstance().apply {
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        )
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun localMillisToUtcDatePickerMillis(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply {
        timeInMillis = localMillis
    }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

@Composable
fun MainTitle(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
}

@Composable
fun StatusPill(
    label: String,
    level: HealthStatusLevel
) {
    val (bg, fg) = when (level) {
        HealthStatusLevel.OPTIMAL -> StatusOptimalBg to StatusOptimal
        HealthStatusLevel.WARNING -> StatusWarningBg to StatusWarning
        HealthStatusLevel.ALERT -> StatusAlertBg to StatusAlert
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Tarjeta de indicador promedio utilizada en el Dashboard principal.
 */
@Composable
fun DashboardMetricCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    softBgColor: Color,
    statusLabel: String? = null,
    statusLevel: HealthStatusLevel? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(softBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (statusLabel != null && statusLevel != null) {
                        StatusPill(label = statusLabel, level = statusLevel)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = unit,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = accentColor,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * Tarjeta de registro diario utilizada dentro del LazyColumn de AllView.
 * Muestra como título principal la fecha del día y los 3 valores registrados.
 */
@Composable
fun SaludRecordCard(
    record: SaludRecord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Fecha",
                            tint = TealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = formatFechaLarga(record.fecha),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver o editar registro",
                    tint = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniChip(
                    label = "Presión",
                    value = "${record.presionSistolica}/${record.presionDiastolica}",
                    unit = "mmHg",
                    accentColor = PressureAccent,
                    bgColor = PressureSoftBg,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniChip(
                    label = "Azúcar",
                    value = formatAzucar(record.azucar),
                    unit = "mg/dL",
                    accentColor = GlucoseAccent,
                    bgColor = GlucoseSoftBg,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniChip(
                    label = "Oxígeno",
                    value = "${record.oxigenacion}%",
                    unit = "SpO2",
                    accentColor = OxygenAccent,
                    bgColor = OxygenSoftBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricMiniChip(
    label: String,
    value: String,
    unit: String,
    accentColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            color = accentColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = unit,
            fontSize = 10.sp,
            color = TextSecondary
        )
    }
}

/**
 * Formulario compartido entre AddView y EditView para capturar o actualizar los 3 datos diarios.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaludFormContent(
    state: SaludFormState,
    buttonText: String,
    onFechaChange: (Long) -> Unit,
    onSistolicaChange: (String) -> Unit,
    onDiastolicaChange: (String) -> Unit,
    onOxigenacionChange: (String) -> Unit,
    onAzucarChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localMillisToUtcDatePickerMillis(state.fecha)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selected ->
                            onFechaChange(utcDatePickerMillisToLocalNoon(selected))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = TealPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Selector de Fecha del Registro
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, OutlineLight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Seleccionar fecha",
                            tint = TealPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Fecha del registro",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = formatFechaLarga(state.fecha),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "Cambiar",
                    color = TealPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        // Sección 1: Presión Arterial
        FormSectionCard(
            title = "Presión Arterial",
            subtitle = "Referencia normal aproximada: 120 / 80 mmHg",
            icon = Icons.Default.MonitorHeart,
            accentColor = PressureAccent,
            softBgColor = PressureSoftBg
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SaludNumberField(
                    value = state.presionSistolica,
                    onValueChange = onSistolicaChange,
                    label = "Sistólica",
                    placeholder = "120",
                    suffix = "mmHg",
                    errorMessage = state.errorSistolica,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                SaludNumberField(
                    value = state.presionDiastolica,
                    onValueChange = onDiastolicaChange,
                    label = "Diastólica",
                    placeholder = "80",
                    suffix = "mmHg",
                    errorMessage = state.errorDiastolica,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sección 2: Oxigenación en Sangre
        FormSectionCard(
            title = "Oxigenación en Sangre",
            subtitle = "Saturación de oxígeno (SpO2) ideal: 95% - 100%",
            icon = Icons.Default.Air,
            accentColor = OxygenAccent,
            softBgColor = OxygenSoftBg
        ) {
            SaludNumberField(
                value = state.oxigenacion,
                onValueChange = onOxigenacionChange,
                label = "Oxigenación",
                placeholder = "98",
                suffix = "%",
                errorMessage = state.errorOxigenacion,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Sección 3: Azúcar en Sangre (Diabetes / Glucosa)
        FormSectionCard(
            title = "Azúcar en Sangre (Diabetes)",
            subtitle = "Glucosa en ayunas de referencia: 70 - 100 mg/dL",
            icon = Icons.Default.Bloodtype,
            accentColor = GlucoseAccent,
            softBgColor = GlucoseSoftBg
        ) {
            SaludNumberField(
                value = state.azucar,
                onValueChange = onAzucarChange,
                label = "Nivel de azúcar",
                placeholder = "95",
                suffix = "mg/dL",
                errorMessage = state.errorAzucar,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        PrimaryActionButton(
            text = buttonText,
            icon = Icons.Default.Save,
            onClick = onSave
        )
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    softBgColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(softBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SaludNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    suffix: String,
    errorMessage: String?,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        suffix = { Text(suffix, color = TextSecondary, fontSize = 13.sp) },
        isError = errorMessage != null,
        supportingText = errorMessage?.let { msg -> { Text(msg) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TealPrimary,
            focusedLabelColor = TealPrimary,
            unfocusedBorderColor = OutlineLight
        ),
        modifier = modifier
    )
}
