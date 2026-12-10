package com.atom.appsalud.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.atom.appsalud.components.DashboardMetricCard
import com.atom.appsalud.components.FloatArrowButton
import com.atom.appsalud.components.MainIconButton
import com.atom.appsalud.components.MainTitle
import com.atom.appsalud.components.PrimaryActionButton
import com.atom.appsalud.components.TrendChartCard
import com.atom.appsalud.components.evaluarAzucar
import com.atom.appsalud.components.evaluarOxigenacion
import com.atom.appsalud.components.evaluarPresion
import com.atom.appsalud.components.formatAzucar
import com.atom.appsalud.components.formatFechaLarga
import com.atom.appsalud.ui.theme.BackgroundLight
import com.atom.appsalud.ui.theme.BlueSecondary
import com.atom.appsalud.ui.theme.GlucoseAccent
import com.atom.appsalud.ui.theme.GlucoseSoftBg
import com.atom.appsalud.ui.theme.OutlineLight
import com.atom.appsalud.ui.theme.OxygenAccent
import com.atom.appsalud.ui.theme.OxygenSoftBg
import com.atom.appsalud.ui.theme.PressureAccent
import com.atom.appsalud.ui.theme.PressureSoftBg
import com.atom.appsalud.ui.theme.SurfaceWhite
import com.atom.appsalud.ui.theme.TealContainer
import com.atom.appsalud.ui.theme.TealPrimary
import com.atom.appsalud.ui.theme.TealPrimaryDark
import com.atom.appsalud.ui.theme.TextPrimary
import com.atom.appsalud.ui.theme.TextSecondary
import com.atom.appsalud.viewModel.SaludViewModel
import kotlin.math.roundToInt

/**
 * Pantalla Principal (HOME / DASHBOARD):
 * - Muestra los promedios globales de azúcar, presión arterial y oxigenación en sangre.
 * - Incluye resumen del último mes y gráfica de tendencia reciente (Propuesta).
 * - Botón flotante con flecha (→) para abrir la lista completa de registros (ALL).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(
    navController: NavController,
    saludVM: SaludViewModel
) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "APP SALUD") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    MainIconButton(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Ver introducción",
                        onClick = { navController.navigate("Onboarding") }
                    )
                },
                actions = {
                    MainIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Nuevo registro",
                        onClick = { navController.navigate("AddView") }
                    )
                }
            )
        },
        floatingActionButton = {
            FloatArrowButton {
                navController.navigate("AllView")
            }
        }
    ) { paddingValues ->
        ContentHomeView(
            paddingValues = paddingValues,
            navController = navController,
            saludVM = saludVM
        )
    }
}

@Composable
private fun ContentHomeView(
    paddingValues: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel
) {
    val summary by saludVM.dashboardSummary.collectAsState()
    val hasData = summary.totalRegistros > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Encabezado del Dashboard + Resumen de actividad (último mes)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(TealPrimaryDark, TealPrimary, BlueSecondary)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "DASHBOARD",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (hasData) "Resumen de tu Salud" else "Bienvenido a App Salud",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = summary.ultimoRegistro?.let {
                            "Último registro: ${formatFechaLarga(it.fecha)}"
                        } ?: "Aún no tienes mediciones guardadas. Agrega tu primer registro diario.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryBadge(
                            label = "Total registros",
                            value = summary.totalRegistros.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryBadge(
                            label = "Últimos 30 días",
                            value = summary.registrosUltimoMes.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Sección de Promedios Generales (3 indicadores solicitados)
        Text(
            text = "Promedios Generales",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )

        val azucarEval = if (hasData) evaluarAzucar(summary.promedioAzucar) else null
        DashboardMetricCard(
            title = "Promedio de Azúcar",
            value = if (hasData) formatAzucar(summary.promedioAzucar) else "--",
            unit = "mg/dL",
            subtitle = if (hasData) "Glucosa promedio de ${summary.totalRegistros} registros" else "Sin registros todavía",
            icon = Icons.Default.Bloodtype,
            accentColor = GlucoseAccent,
            softBgColor = GlucoseSoftBg,
            statusLabel = azucarEval?.first,
            statusLevel = azucarEval?.second
        )

        val presionEval = if (hasData) {
            evaluarPresion(summary.promedioSistolica, summary.promedioDiastolica)
        } else null
        DashboardMetricCard(
            title = "Promedio de Presión",
            value = if (hasData) {
                "${summary.promedioSistolica.roundToInt()}/${summary.promedioDiastolica.roundToInt()}"
            } else "--/--",
            unit = "mmHg",
            subtitle = if (hasData) "Sistólica / Diastólica promedio" else "Sin registros todavía",
            icon = Icons.Default.MonitorHeart,
            accentColor = PressureAccent,
            softBgColor = PressureSoftBg,
            statusLabel = presionEval?.first,
            statusLevel = presionEval?.second
        )

        val oxigenoEval = if (hasData) evaluarOxigenacion(summary.promedioOxigenacion) else null
        DashboardMetricCard(
            title = "Oxigenación en Sangre",
            value = if (hasData) "${summary.promedioOxigenacion.roundToInt()}" else "--",
            unit = "% SpO2",
            subtitle = if (hasData) "Saturación de oxígeno promedio" else "Sin registros todavía",
            icon = Icons.Default.Air,
            accentColor = OxygenAccent,
            softBgColor = OxygenSoftBg,
            statusLabel = oxigenoEval?.first,
            statusLevel = oxigenoEval?.second
        )

        // Gráfica de Tendencia Reciente o tarjeta de inicio
        if (hasData) {
            TrendChartCard(records = summary.tendenciaReciente)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { navController.navigate("AddView") },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = TealContainer,
                        contentColor = TealPrimaryDark
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nuevo registro", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { navController.navigate("AllView") },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, TealPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ListAlt,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ver historial", color = TealPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, OutlineLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Comienza tu seguimiento diario",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cuando agregues tus mediciones de presión, azúcar y oxigenación, verás aquí tus promedios y gráficas de tendencia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryActionButton(
                        text = "Agregar primer registro",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate("AddView") }
                    )
                }
            }
        }

        // Espacio extra para no quedar detrás del FloatingActionButton
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun SummaryBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp
        )
    }
}
