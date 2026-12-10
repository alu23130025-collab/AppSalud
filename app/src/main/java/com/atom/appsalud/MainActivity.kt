package com.atom.appsalud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.atom.appsalud.navigation.NavManager
import com.atom.appsalud.ui.theme.AppSaludTheme
import com.atom.appsalud.viewModel.FormViewModel
import com.atom.appsalud.viewModel.SaludViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val saludVM: SaludViewModel by viewModels()
        val formVM: FormViewModel by viewModels()

        setContent {
            AppSaludTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavManager(
                        saludVM = saludVM,
                        formVM = formVM
                    )
                }
            }
        }
    }
}
