package com.studytrack.india.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.studytrack.india.presentation.debug.DevMenuScreen
import com.studytrack.india.presentation.home.HomeStubScreen
import com.studytrack.india.presentation.onboarding.ProfileSelectionScreen
import com.studytrack.india.presentation.period.PeriodEditScreen
import com.studytrack.india.presentation.period.PeriodEditViewModel
import com.studytrack.india.presentation.period.PeriodListScreen
import com.studytrack.india.presentation.settings.SettingsScreen

@Composable
fun AppNavHost(navController: NavHostController, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Destinations.ProfileSelection.route) {
            ProfileSelectionScreen(onOnboardingComplete = {
                navController.navigate(Destinations.Home.route) {
                    popUpTo(Destinations.ProfileSelection.route) { inclusive = true }
                }
            })
        }

        composable(Destinations.Home.route) {
            HomeStubScreen(onOpenSettings = { navController.navigate(Destinations.Settings.route) })
        }

        composable(Destinations.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenPeriodList = { navController.navigate(Destinations.PeriodList.route) },
                onOpenDevMenu = { navController.navigate(Destinations.DevMenu.route) }
            )
        }

        composable(Destinations.DevMenu.route) {
            DevMenuScreen(onBack = { navController.popBackStack() })
        }

        composable(Destinations.PeriodList.route) {
            PeriodListScreen(
                onBack = { navController.popBackStack() },
                onAddPeriod = { navController.navigate(Destinations.PeriodEdit.build(null)) },
                onEditPeriod = { id -> navController.navigate(Destinations.PeriodEdit.build(id)) }
            )
        }

        composable(
            route = Destinations.PeriodEdit.route,
            arguments = listOf(navArgument(PeriodEditViewModel.ARG_PERIOD_ID) {
                type = NavType.LongType
                defaultValue = PeriodEditViewModel.NEW_PERIOD_SENTINEL
            })
        ) {
            PeriodEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
