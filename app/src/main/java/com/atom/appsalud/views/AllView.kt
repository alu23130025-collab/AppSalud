package com.atom.appsalud.views

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.atom.appsalud.components.FloatAddButton
import com.atom.appsalud.components.MainIconButton
import com.atom.appsalud.components.MainTitle
import com.atom.appsalud.components.PrimaryActionButton
import com.atom.appsalud.components.SaludRecordCard
import com.atom.appsalud.ui.theme.BackgroundLight
import com.atom.appsalud.ui.theme.StatusAlert
import com.atom.appsalud.ui.theme.SurfaceVariantLight
import com.atom.appsalud.ui.theme.TealPrimary
import com.atom.appsalud.ui.theme.TextPrimary
import com.atom.appsalud.ui.theme.TextSecondary
import com.atom.appsalud.viewModel.SaludViewModel
import kotlinx.coroutines.launch
import me.saket.swipe.SwipeAction
import me.saket.swipe.SwipeableActionsBox

/**
 * Pantalla ALL (Todos los registros):
 * - Lista LazyColumn con cada registro identificado por la fecha de ese día.
 * - Al tocar un registro navega a EditView/{id} para visualizarlo o editarlo.
 * - Al deslizar (Swipe) hacia la izquierda o derecha elimina el registro de Room.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllView(
    navController: NavController,
    saludVM: SaludViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "Mis Registros") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    MainIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        onClick = { navController.popBackStack() }
                    )
                }
            )
        },
        floatingActionButton = {
            FloatAddButton {
                navController.navigate("AddView")
            }
        }
    ) { paddingValues ->
        ContentAllView(
            paddingValues = paddingValues,
            navController = navController,
            saludVM = saludVM,
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
private fun ContentAllView(
    paddingValues: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel,
    snackbarHostState: SnackbarHostState
) {
    val registrosList by saludVM.registrosList.collectAsState()
    val scope = rememberCoroutineScope()

    if (registrosList.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.EventNote,
                contentDescription = null,
                tint = TealPrimary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Sin registros todavía",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Agrega tu primer registro diario de presión arterial, azúcar y oxigenación.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryActionButton(
                text = "Nuevo registro",
                icon = Icons.Default.Add,
                onClick = { navController.navigate("AddView") }
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        // Aviso discreto de interacción (tocar para editar, deslizar para eliminar)
        Surface(
            color = SurfaceVariantLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Toca un día para ver/editar · Desliza para eliminar",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
        ) {
            items(
                items = registrosList,
                key = { it.id }
            ) { item ->
                val deleteAction = SwipeAction(
                    icon = rememberVectorPainter(Icons.Default.Delete),
                    background = StatusAlert,
                    onSwipe = {
                        saludVM.deleteRegistro(item)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = "Registro eliminado",
                                actionLabel = "Deshacer",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                saludVM.addRegistro(item)
                            }
                        }
                    }
                )

                SwipeableActionsBox(
                    startActions = listOf(deleteAction),
                    endActions = listOf(deleteAction),
                    swipeThreshold = 160.dp,
                    backgroundUntilSwipeThreshold = Color(0xFFFEE2E2)
                ) {
                    SaludRecordCard(
                        record = item,
                        onClick = { navController.navigate("EditView/${item.id}") }
                    )
                }
            }
        }
    }
}
