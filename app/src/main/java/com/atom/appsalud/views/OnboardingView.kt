package com.atom.appsalud.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.InsertChartOutlined
import androidx.compose.material.icons.filled.SwipeLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.atom.appsalud.components.PrimaryActionButton
import com.atom.appsalud.ui.theme.BackgroundLight
import com.atom.appsalud.ui.theme.BlueContainer
import com.atom.appsalud.ui.theme.BlueSecondary
import com.atom.appsalud.ui.theme.IndigoContainer
import com.atom.appsalud.ui.theme.IndigoTertiary
import com.atom.appsalud.ui.theme.OutlineLight
import com.atom.appsalud.ui.theme.TealContainer
import com.atom.appsalud.ui.theme.TealPrimary
import com.atom.appsalud.ui.theme.TextPrimary
import com.atom.appsalud.ui.theme.TextSecondary
import com.atom.appsalud.viewModel.SaludViewModel
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

/**
 * Pantalla de Onboarding que se presenta únicamente la primera vez que el usuario abre la app.
 */
@Composable
fun OnboardingView(
    navController: NavController,
    saludVM: SaludViewModel
) {
    val pages = listOf(
        OnboardingPageData(
            title = "Tu salud diaria en un solo lugar",
            description = "Registra cada día tu presión arterial, nivel de azúcar en sangre y porcentaje de oxigenación de manera rápida y segura.",
            icon = Icons.Default.HealthAndSafety,
            accentColor = TealPrimary,
            containerColor = TealContainer
        ),
        OnboardingPageData(
            title = "Promedios y tendencias claras",
            description = "Consulta al instante el promedio general de tus indicadores, tu actividad del último mes y gráficas de evolución en el Dashboard.",
            icon = Icons.Default.InsertChartOutlined,
            accentColor = BlueSecondary,
            containerColor = BlueContainer
        ),
        OnboardingPageData(
            title = "Control total de tu historial",
            description = "Revisa tus registros ordenados por fecha, edita cualquier medición con un toque o desliza para eliminar un registro.",
            icon = Icons.Default.SwipeLeft,
            accentColor = IndigoTertiary,
            containerColor = IndigoContainer
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    fun finishOnboarding() {
        saludVM.completeOnboarding()
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        } else {
            navController.navigate("Home") {
                popUpTo("Onboarding") { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Botón superior para omitir
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (pagerState.currentPage < pages.lastIndex) {
                    TextButton(onClick = { finishOnboarding() }) {
                        Text(
                            text = "Omitir",
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }

            // Contenido deslizable
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .clip(CircleShape)
                            .background(page.containerColor.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(page.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = page.title,
                                tint = Color.White,
                                modifier = Modifier.size(62.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 23.sp
                    )
                }
            }

            // Indicadores de página
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (isSelected) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) TealPrimary else OutlineLight)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            val isLastPage = pagerState.currentPage == pages.lastIndex
            PrimaryActionButton(
                text = if (isLastPage) "Comenzar" else "Siguiente",
                icon = if (isLastPage) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    if (isLastPage) {
                        finishOnboarding()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
