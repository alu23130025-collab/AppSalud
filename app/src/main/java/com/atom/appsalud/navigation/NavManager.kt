package com.atom.appsalud.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atom.appsalud.viewModel.FormViewModel
import com.atom.appsalud.viewModel.SaludViewModel
import com.atom.appsalud.views.AddView
import com.atom.appsalud.views.AllView
import com.atom.appsalud.views.EditView
import com.atom.appsalud.views.HomeView
import com.atom.appsalud.views.OnboardingView
import com.atom.appsalud.views.SplashView

/**
 * Gestor central de navegación de App Salud.
 * - Primera apertura: inicia en "Onboarding".
 * - Aperturas posteriores: inicia en "Splash" y luego navega a "Home".
 */
@Composable
fun NavManager(
    saludVM: SaludViewModel,
    formVM: FormViewModel
) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (saludVM.isOnboardingCompleted()) "Splash" else "Onboarding"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("Onboarding") {
            OnboardingView(navController = navController, saludVM = saludVM)
        }
        composable("Splash") {
            SplashView(navController = navController)
        }
        composable("Home") {
            HomeView(navController = navController, saludVM = saludVM)
        }
        composable("AllView") {
            AllView(navController = navController, saludVM = saludVM)
        }
        composable("AddView") {
            AddView(navController = navController, formVM = formVM, saludVM = saludVM)
        }
        composable(
            route = "EditView/{id}",
            arguments = listOf(
                navArgument("id") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            EditView(
                navController = navController,
                formVM = formVM,
                saludVM = saludVM,
                id = id
            )
        }
    }
}
