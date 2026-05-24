package com.studytrack.india.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.studytrack.india.presentation.debug.DevMenuScreen
import com.studytrack.india.presentation.holiday.HolidayEditScreen
import com.studytrack.india.presentation.holiday.HolidayEditViewModel
import com.studytrack.india.presentation.holiday.HolidayListScreen
import com.studytrack.india.presentation.home.HomeStubScreen
import com.studytrack.india.presentation.onboarding.ProfileSelectionScreen
import com.studytrack.india.presentation.period.PeriodEditScreen
import com.studytrack.india.presentation.period.PeriodEditViewModel
import com.studytrack.india.presentation.period.PeriodListScreen
import com.studytrack.india.presentation.settings.SettingsScreen
import com.studytrack.india.presentation.subject.SubjectEditScreen
import com.studytrack.india.presentation.subject.SubjectEditViewModel
import com.studytrack.india.presentation.subject.SubjectListScreen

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
            HomeStubScreen(
                onOpenSettings = { navController.navigate(Destinations.Settings.route) },
                onOpenSubjects = { navController.navigate(Destinations.SubjectList.route) }
            )
        }

        composable(Destinations.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenPeriodList = { navController.navigate(Destinations.PeriodList.route) },
                onOpenHolidayList = { navController.navigate(Destinations.HolidayList.route) },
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

        composable(Destinations.HolidayList.route) {
            HolidayListScreen(
                onBack = { navController.popBackStack() },
                onAddHoliday = { navController.navigate(Destinations.HolidayEdit.build(null)) },
                onEditHoliday = { id -> navController.navigate(Destinations.HolidayEdit.build(id)) }
            )
        }

        composable(
            route = Destinations.HolidayEdit.route,
            arguments = listOf(navArgument(HolidayEditViewModel.ARG_HOLIDAY_ID) {
                type = NavType.LongType
                defaultValue = HolidayEditViewModel.NEW_HOLIDAY_SENTINEL
            })
        ) {
            HolidayEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Destinations.SubjectList.route) {
            SubjectListScreen(
                onBack = { navController.popBackStack() },
                onAddSubject = { navController.navigate(Destinations.SubjectEdit.build(null)) },
                onEditSubject = { id -> navController.navigate(Destinations.SubjectEdit.build(id)) }
            )
        }

        composable(
            route = Destinations.SubjectEdit.route,
            arguments = listOf(navArgument(SubjectEditViewModel.ARG_SUBJECT_ID) {
                type = NavType.LongType
                defaultValue = SubjectEditViewModel.NEW_SUBJECT_SENTINEL
            })
        ) {
            SubjectEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
