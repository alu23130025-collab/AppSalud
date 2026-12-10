package com.atom.appsalud.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.atom.appsalud.components.MainIconButton
import com.atom.appsalud.components.MainTitle
import com.atom.appsalud.components.SaludFormContent
import com.atom.appsalud.ui.theme.BackgroundLight
import com.atom.appsalud.viewModel.FormViewModel
import com.atom.appsalud.viewModel.SaludViewModel

/**
 * Pantalla EDIT: Visualiza los datos de un registro seleccionado y permite actualizarlos en Room.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditView(
    navController: NavController,
    formVM: FormViewModel,
    saludVM: SaludViewModel,
    id: Long
) {
    LaunchedEffect(id) {
        formVM.loadRegistroById(id)
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "Editar Registro") },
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
        }
    ) { paddingValues ->
        if (!formVM.state.isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                SaludFormContent(
                    state = formVM.state,
                    buttonText = "Guardar",
                    onFechaChange = { formVM.onFechaChange(it) },
                    onSistolicaChange = { formVM.onSistolicaChange(it) },
                    onDiastolicaChange = { formVM.onDiastolicaChange(it) },
                    onOxigenacionChange = { formVM.onOxigenacionChange(it) },
                    onAzucarChange = { formVM.onAzucarChange(it) },
                    onSave = {
                        val record = formVM.validateAndBuildRecord()
                        if (record != null) {
                            saludVM.updateRegistro(record)
                            navController.popBackStack()
                        }
                    }
                )
            }
        }
    }
}
