package com.studytrack.india.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.studytrack.india.presentation.attendance.AttendanceDetailScreen
import com.studytrack.india.presentation.attendance.AttendanceRecordEditScreen
import com.studytrack.india.presentation.attendance.AttendanceRecordEditViewModel
import com.studytrack.india.presentation.attendance.AttendanceSummaryScreen
import com.studytrack.india.presentation.debug.DevMenuScreen
import com.studytrack.india.presentation.holiday.HolidayEditScreen
import com.studytrack.india.presentation.holiday.HolidayEditViewModel
import com.studytrack.india.presentation.holiday.HolidayListScreen
import com.studytrack.india.presentation.battery.BatteryWalkthroughScreen
import com.studytrack.india.presentation.home.HomeScreen
import com.studytrack.india.presentation.subject.SubjectDetailScreen
import com.studytrack.india.presentation.logbook.LogbookDetailScreen
import com.studytrack.india.presentation.logbook.LogbookEditScreen
import com.studytrack.india.presentation.logbook.LogbookListScreen
import com.studytrack.india.presentation.logbook.LogbookPhotoViewerScreen
import com.studytrack.india.presentation.onboarding.ProfileSelectionScreen
import com.studytrack.india.presentation.period.PeriodEditScreen
import com.studytrack.india.presentation.period.PeriodEditViewModel
import com.studytrack.india.presentation.period.PeriodListScreen
import com.studytrack.india.presentation.posting.PostingEditScreen
import com.studytrack.india.presentation.posting.PostingEditViewModel
import com.studytrack.india.presentation.posting.PostingListScreen
import com.studytrack.india.presentation.posting.PostingListViewModel
import com.studytrack.india.presentation.settings.SettingsScreen
import com.studytrack.india.presentation.slot.SlotEditScreen
import com.studytrack.india.presentation.slot.SlotEditViewModel
import com.studytrack.india.presentation.slot.SlotListScreen
import com.studytrack.india.presentation.slot.SlotListViewModel
import com.studytrack.india.presentation.geofence.GeofenceEditScreen
import com.studytrack.india.presentation.geofence.GeofenceListScreen
import com.studytrack.india.presentation.qr.QrManagerScreen
import com.studytrack.india.presentation.qr.QrScannerScreen
import com.studytrack.india.presentation.qr.QrViewScreen
import com.studytrack.india.presentation.quickmark.QuickMarkScreen
import com.studytrack.india.presentation.backup.BackupRestoreScreen
import com.studytrack.india.presentation.backup.CreateBackupScreen
import com.studytrack.india.presentation.backup.RestoreFlowScreen
import com.studytrack.india.presentation.export.ExportScreen
import com.studytrack.india.presentation.notifications.NotificationsSettingsScreen
import com.studytrack.india.presentation.study.StudyHistoryScreen
import com.studytrack.india.presentation.study.StudySessionDetailScreen
import com.studytrack.india.presentation.study.StudySessionScreen
import com.studytrack.india.presentation.subject.SubjectEditScreen
import com.studytrack.india.presentation.subject.SubjectEditViewModel
import com.studytrack.india.presentation.subject.SubjectListScreen

@Composable
fun AppNavHost(navController: NavHostController, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Destinations.ProfileSelection.route) {
            ProfileSelectionScreen(
                onOnboardingComplete = {
                    navController.navigate(Destinations.Home.route) {
                        popUpTo(Destinations.ProfileSelection.route) { inclusive = true }
                    }
                },
                onNavigateToRestore = {
                    navController.navigate(Destinations.RestoreFlow.route())
                }
            )
        }

        composable(Destinations.Home.route) {
            HomeScreen(
                onNavigateToBatteryWalkthrough = {
                    navController.navigate(Destinations.BatteryWalkthrough.route())
                },
                onNavigateToSubjectDetail = { id ->
                    navController.navigate(Destinations.SubjectDetail.route(id))
                },
                onNavigateToStudySession = {
                    navController.navigate(Destinations.StudySession.route())
                },
                onNavigateToStudyHistory = {
                    navController.navigate(Destinations.StudyHistory.route())
                },
                onNavigateToAttendanceSummary = {
                    navController.navigate(Destinations.AttendanceSummary.route)
                },
                onNavigateToSubjectList = {
                    navController.navigate(Destinations.SubjectList.route)
                },
                onNavigateToScanQr = {
                    navController.navigate(Destinations.QrScanner.route())
                },
                onNavigateToLogbookList = {
                    navController.navigate(Destinations.LogbookList.route())
                },
                onNavigateToHolidays = {
                    navController.navigate(Destinations.HolidayList.route)
                },
                onNavigateToPeriods = {
                    navController.navigate(Destinations.PeriodList.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Destinations.Settings.route)
                }
            )
        }

        composable(
            route = Destinations.SubjectDetail.ROUTE,
            arguments = listOf(
                navArgument(Destinations.SubjectDetail.ARG_SUBJECT_ID) { type = NavType.LongType }
            )
        ) {
            SubjectDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Destinations.SubjectEdit.build(subjectId = id))
                },
                onNavigateToManageSlots = { id ->
                    navController.navigate(Destinations.SlotList.build(id))
                },
                onNavigateToManagePostings = { id ->
                    navController.navigate(Destinations.PostingList.build(id))
                },
                onNavigateToManageGeofences = { id ->
                    navController.navigate(Destinations.GeofenceList.build(id))
                },
                onNavigateToManageQr = { id ->
                    navController.navigate(Destinations.QrView.route(id))
                },
                onNavigateToLogbook = { id ->
                    navController.navigate(Destinations.LogbookList.route(id))
                },
                onNavigateToStartStudySession = { id ->
                    navController.navigate(Destinations.StudySession.route(id))
                },
                onNavigateToMarkAttendance = { id ->
                    navController.navigate(Destinations.AttendanceRecordEdit.build(subjectId = id, recordId = null))
                },
                onNavigateToAttendanceDetail = { id ->
                    navController.navigate(Destinations.AttendanceDetail.build(id))
                }
            )
        }

        composable(route = Destinations.BatteryWalkthrough.ROUTE) {
            BatteryWalkthroughScreen(onBack = { navController.popBackStack() })
        }

        composable(Destinations.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenPeriodList = { navController.navigate(Destinations.PeriodList.route) },
                onOpenHolidayList = { navController.navigate(Destinations.HolidayList.route) },
                onOpenDevMenu = { navController.navigate(Destinations.DevMenu.route) },
                onNavigateToNotificationsSettings = {
                    navController.navigate(Destinations.NotificationsSettings.route())
                },
                onNavigateToExport = { navController.navigate(Destinations.Export.route) },
                onNavigateToBackupRestore = {
                    navController.navigate(Destinations.BackupRestore.route())
                }
            )
        }

        composable(route = Destinations.BackupRestore.ROUTE) {
            BackupRestoreScreen(
                onBack = { navController.popBackStack() },
                onNavigateToCreate = { navController.navigate(Destinations.CreateBackup.route()) },
                onNavigateToRestore = { navController.navigate(Destinations.RestoreFlow.route()) }
            )
        }

        composable(route = Destinations.CreateBackup.ROUTE) {
            CreateBackupScreen(onBack = { navController.popBackStack() })
        }

        composable(route = Destinations.RestoreFlow.ROUTE) {
            RestoreFlowScreen(onBack = { navController.popBackStack() })
        }

        composable(route = Destinations.NotificationsSettings.ROUTE) {
            NotificationsSettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(Destinations.Export.route) {
            ExportScreen(onBack = { navController.popBackStack() })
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
                onSubjectClick = { id -> navController.navigate(Destinations.SubjectDetail.route(id)) },
                onOpenSlots = { id -> navController.navigate(Destinations.SlotList.build(id)) },
                onOpenPostings = { id -> navController.navigate(Destinations.PostingList.build(id)) },
                onOpenGeofences = { id -> navController.navigate(Destinations.GeofenceList.build(id)) },
                onOpenQrManagement = { id -> navController.navigate(Destinations.QrView.route(id)) },
                onOpenAttendance = { id -> navController.navigate(Destinations.AttendanceDetail.build(id)) },
                onOpenLogbook = { id -> navController.navigate(Destinations.LogbookList.route(id)) },
                onStartStudySession = { id ->
                    navController.navigate(Destinations.StudySession.route(id))
                }
            )
        }

        composable(Destinations.AttendanceSummary.route) {
            AttendanceSummaryScreen(
                onBack = { navController.popBackStack() },
                onAddRecord = {
                    navController.navigate(Destinations.AttendanceRecordEdit.build(null, null))
                },
                onOpenSubject = { id ->
                    navController.navigate(Destinations.AttendanceDetail.build(id))
                }
            )
        }

        composable(
            route = Destinations.AttendanceDetail.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: -1L
            AttendanceDetailScreen(
                onBack = { navController.popBackStack() },
                onAddRecord = {
                    navController.navigate(Destinations.AttendanceRecordEdit.build(subjectId, null))
                },
                onEditRecord = { recordId ->
                    navController.navigate(Destinations.AttendanceRecordEdit.build(subjectId, recordId))
                }
            )
        }

        composable(
            route = Destinations.AttendanceRecordEdit.route,
            arguments = listOf(
                navArgument(AttendanceRecordEditViewModel.ARG_SUBJECT_ID) {
                    type = NavType.LongType; defaultValue = AttendanceRecordEditViewModel.NEW_RECORD_SENTINEL
                },
                navArgument(AttendanceRecordEditViewModel.ARG_RECORD_ID) {
                    type = NavType.LongType; defaultValue = AttendanceRecordEditViewModel.NEW_RECORD_SENTINEL
                }
            )
        ) {
            AttendanceRecordEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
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

        composable(
            route = Destinations.SlotList.route,
            arguments = listOf(navArgument(SlotListViewModel.ARG_SUBJECT_ID) {
                type = NavType.LongType
            })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong(SlotListViewModel.ARG_SUBJECT_ID) ?: -1L
            SlotListScreen(
                onBack = { navController.popBackStack() },
                onAddSlot = { navController.navigate(Destinations.SlotEdit.build(subjectId, null)) },
                onEditSlot = { slotId ->
                    navController.navigate(Destinations.SlotEdit.build(subjectId, slotId))
                }
            )
        }

        composable(
            route = Destinations.SlotEdit.route,
            arguments = listOf(
                navArgument(SlotEditViewModel.ARG_SUBJECT_ID) { type = NavType.LongType },
                navArgument(SlotEditViewModel.ARG_SLOT_ID) {
                    type = NavType.LongType
                    defaultValue = SlotEditViewModel.NEW_SLOT_SENTINEL
                }
            )
        ) {
            SlotEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Destinations.PostingList.route,
            arguments = listOf(navArgument(PostingListViewModel.ARG_SUBJECT_ID) {
                type = NavType.LongType
            })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong(PostingListViewModel.ARG_SUBJECT_ID) ?: -1L
            PostingListScreen(
                onBack = { navController.popBackStack() },
                onAddPosting = { navController.navigate(Destinations.PostingEdit.build(subjectId, null)) },
                onEditPosting = { postingId ->
                    navController.navigate(Destinations.PostingEdit.build(subjectId, postingId))
                }
            )
        }

        composable(
            route = Destinations.PostingEdit.route,
            arguments = listOf(
                navArgument(PostingEditViewModel.ARG_SUBJECT_ID) { type = NavType.LongType },
                navArgument(PostingEditViewModel.ARG_POSTING_ID) {
                    type = NavType.LongType
                    defaultValue = PostingEditViewModel.NEW_POSTING_SENTINEL
                }
            )
        ) {
            PostingEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Destinations.GeofenceList.route,
            arguments = listOf(navArgument(Destinations.GeofenceList.ARG_SUBJECT_ID) { type = NavType.LongType })
        ) {
            GeofenceListScreen(
                onBack = { navController.popBackStack() },
                onOpenEdit = { sid, gid -> navController.navigate(Destinations.GeofenceEdit.build(sid, gid)) }
            )
        }

        composable(
            route = Destinations.GeofenceEdit.route,
            arguments = listOf(
                navArgument(Destinations.GeofenceEdit.ARG_SUBJECT_ID) { type = NavType.LongType },
                navArgument(Destinations.GeofenceEdit.ARG_GEOFENCE_ID) {
                    type = NavType.LongType; defaultValue = 0L
                }
            )
        ) {
            GeofenceEditScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Destinations.QrScanner.route) {
            QrScannerScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Destinations.QrManager.route) {
            QrManagerScreen(
                onBack = { navController.popBackStack() },
                onOpenSubjectQr = { subjectId ->
                    navController.navigate(Destinations.QrView.route(subjectId))
                }
            )
        }

        composable(
            route = Destinations.QrView.route,
            arguments = listOf(
                navArgument(Destinations.QrView.ARG_SUBJECT_ID) { type = NavType.LongType }
            )
        ) { entry ->
            val subjectId = entry.arguments?.getLong(Destinations.QrView.ARG_SUBJECT_ID) ?: 0L
            QrViewScreen(
                subjectId = subjectId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Destinations.QuickMark.route,
            arguments = listOf(
                navArgument(Destinations.QuickMark.ARG_SLOT_ID) { type = NavType.LongType },
                navArgument(Destinations.QuickMark.ARG_DATE) { type = NavType.StringType }
            )
        ) {
            QuickMarkScreen(onBack = { navController.popBackStack() })
        }

        // Module 12 — Logbook routes
        composable(
            route = Destinations.LogbookList.ROUTE,
            arguments = listOf(
                navArgument(Destinations.LogbookList.ARG_SUBJECT_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            LogbookListScreen(
                onBack = { navController.popBackStack() },
                onNavigateToEdit = { subjectId, entryId ->
                    navController.navigate(Destinations.LogbookEdit.route(subjectId, entryId))
                },
                onNavigateToDetail = { entryId ->
                    navController.navigate(Destinations.LogbookDetail.route(entryId))
                }
            )
        }

        composable(
            route = Destinations.LogbookEdit.ROUTE,
            arguments = listOf(
                navArgument(Destinations.LogbookEdit.ARG_SUBJECT_ID) {
                    type = NavType.LongType
                },
                navArgument(Destinations.LogbookEdit.ARG_ENTRY_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            LogbookEditScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Destinations.LogbookDetail.ROUTE,
            arguments = listOf(
                navArgument(Destinations.LogbookDetail.ARG_ENTRY_ID) {
                    type = NavType.LongType
                }
            )
        ) {
            LogbookDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigateToEdit = { subjectId, entryId ->
                    navController.navigate(Destinations.LogbookEdit.route(subjectId, entryId)) {
                        popUpTo(Destinations.LogbookDetail.ROUTE) { inclusive = true }
                    }
                },
                onNavigateToPhotoViewer = { path ->
                    navController.navigate(Destinations.LogbookPhotoViewer.route(path))
                }
            )
        }

        composable(
            route = Destinations.LogbookPhotoViewer.ROUTE,
            arguments = listOf(
                navArgument(Destinations.LogbookPhotoViewer.ARG_PATH) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val rawPath = backStackEntry.arguments?.getString(Destinations.LogbookPhotoViewer.ARG_PATH).orEmpty()
            val decoded = android.net.Uri.decode(rawPath)
            LogbookPhotoViewerScreen(
                photoAbsolutePath = decoded,
                onBack = { navController.popBackStack() }
            )
        }

        // Module 13 — Study Session Timer routes
        composable(
            route = Destinations.StudySession.ROUTE,
            arguments = listOf(
                navArgument(Destinations.StudySession.ARG_SUBJECT_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            StudySessionScreen(onBack = { navController.popBackStack() })
        }

        composable(route = Destinations.StudyHistory.ROUTE) {
            StudyHistoryScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { id ->
                    navController.navigate(Destinations.StudySessionDetail.route(id))
                }
            )
        }

        composable(
            route = Destinations.StudySessionDetail.ROUTE,
            arguments = listOf(
                navArgument(Destinations.StudySessionDetail.ARG_ID) {
                    type = NavType.LongType
                }
            )
        ) {
            StudySessionDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
