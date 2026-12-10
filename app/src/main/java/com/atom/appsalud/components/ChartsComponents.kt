package com.atom.appsalud.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atom.appsalud.model.SaludRecord
import com.atom.appsalud.ui.theme.GlucoseAccent
import com.atom.appsalud.ui.theme.OutlineLight
import com.atom.appsalud.ui.theme.OxygenAccent
import com.atom.appsalud.ui.theme.PressureAccent
import com.atom.appsalud.ui.theme.SurfaceVariantLight
import com.atom.appsalud.ui.theme.SurfaceWhite
import com.atom.appsalud.ui.theme.TextPrimary
import com.atom.appsalud.ui.theme.TextSecondary
import kotlin.math.max

private enum class ChartMetric(val label: String, val unit: String, val color: Color) {
    AZUCAR("Azúcar", "mg/dL", GlucoseAccent),
    PRESION("Presión", "mmHg (Sist.)", PressureAccent),
    OXIGENO("Oxígeno", "% SpO2", OxygenAccent)
}

/**
 * Gráfica de tendencia reciente para el Dashboard (Propuesta de valor agregado).
 * Permite alternar entre Azúcar, Presión (sistólica) y Oxigenación de los últimos registros.
 */
@Composable
fun TrendChartCard(
    records: List<SaludRecord>,
    modifier: Modifier = Modifier
) {
    var selectedMetric by remember { mutableStateOf(ChartMetric.AZUCAR) }

    val values: List<Float> = remember(records, selectedMetric) {
        records.map { record ->
            when (selectedMetric) {
                ChartMetric.AZUCAR -> record.azucar.toFloat()
                ChartMetric.PRESION -> record.presionSistolica.toFloat()
                ChartMetric.OXIGENO -> record.oxigenacion.toFloat()
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tendencia Reciente",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Últimos ${records.size} registros (${selectedMetric.unit})",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selector de indicador
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceVariantLight)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ChartMetric.entries.forEach { metric ->
                    val isSelected = metric == selectedMetric
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SurfaceWhite else Color.Transparent)
                            .clickable { selectedMetric = metric }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = metric.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) metric.color else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val minVal = values.minOrNull() ?: 0f
            val maxVal = values.maxOrNull() ?: 100f
            val padding = max((maxVal - minVal) * 0.25f, 5f)
            val chartMin = max(0f, minVal - padding)
            val chartMax = maxVal + padding
            val range = max(chartMax - chartMin, 1f)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val width = size.width
                val height = size.height
                val gridLines = 3

                // Líneas horizontales guía
                for (i in 0..gridLines) {
                    val y = height * (i.toFloat() / gridLines)
                    drawLine(
                        color = OutlineLight,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (values.isEmpty()) return@Canvas

                val stepX = if (values.size > 1) width / (values.size - 1) else 0f
                val points = values.mapIndexed { index, value ->
                    val x = if (values.size == 1) width / 2f else index * stepX
                    val normalized = (value - chartMin) / range
                    val y = height - (normalized * height)
                    Offset(x, y)
                }

                if (points.size > 1) {
                    // Área sombreada bajo la curva
                    val fillPath = Path().apply {
                        moveTo(points.first().x, height)
                        points.forEach { pt -> lineTo(pt.x, pt.y) }
                        lineTo(points.last().x, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                selectedMetric.color.copy(alpha = 0.22f),
                                selectedMetric.color.copy(alpha = 0.0f)
                            )
                        )
                    )

                    // Línea principal
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = selectedMetric.color,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Puntos en cada registro
                points.forEach { pt ->
                    drawCircle(
                        color = SurfaceWhite,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = selectedMetric.color,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Etiquetas de fechas y valores en el eje X
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (records.size == 1) Arrangement.Center else Arrangement.SpaceBetween
            ) {
                records.forEachIndexed { index, record ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedMetric == ChartMetric.AZUCAR) {
                                formatAzucar(record.azucar)
                            } else {
                                values[index].toInt().toString()
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = selectedMetric.color
                        )
                        Text(
                            text = formatFechaCorta(record.fecha),
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
