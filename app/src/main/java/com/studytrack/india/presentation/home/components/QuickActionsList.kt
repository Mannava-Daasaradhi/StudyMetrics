package com.studytrack.india.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun QuickActionsList(
    isMedical: Boolean,
    onStudySession: () -> Unit,
    onStudyHistory: () -> Unit,
    onAttendanceSummary: () -> Unit,
    onSubjectList: () -> Unit,
    onScanQr: () -> Unit,
    onLogbook: () -> Unit,
    onHolidays: () -> Unit,
    onPeriods: () -> Unit,
    onSettings: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        colors = CardDefaults.outlinedCardColors()
    ) {
        Column {
            ActionRow("Start study session", Icons.Outlined.Timer, onStudySession)
            Divider()
            ActionRow("Study history", Icons.Outlined.History, onStudyHistory)
            Divider()
            ActionRow("Attendance summary", Icons.Outlined.Assignment, onAttendanceSummary)
            Divider()
            ActionRow("Subjects", Icons.Outlined.School, onSubjectList)
            Divider()
            ActionRow("Scan QR", Icons.Outlined.QrCodeScanner, onScanQr)
            if (isMedical) {
                Divider()
                ActionRow("Logbook", Icons.Outlined.MenuBook, onLogbook)
            }
            Divider()
            ActionRow("Holidays", Icons.Outlined.CalendarMonth, onHolidays)
            Divider()
            ActionRow("Academic periods", Icons.Outlined.DateRange, onPeriods)
            Divider()
            ActionRow("Settings", Icons.Outlined.Settings, onSettings)
        }
    }
}

@Composable
private fun ActionRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    )
}
