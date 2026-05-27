package com.studytrack.india.presentation.logbook.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectPickerSheet(
    subjects: List<Subject>,
    onPick: (Subject) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        if (subjects.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No subjects in the active period. Create one first.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            return@ModalBottomSheet
        }

        val clinical = subjects.filter {
            it.classType == MedicalClassType.CLINICAL_POSTING ||
                    it.classType == MedicalClassType.WARD_ROUND
        }.sortedBy { it.name }
        val others = subjects.filterNot {
            it.classType == MedicalClassType.CLINICAL_POSTING ||
                    it.classType == MedicalClassType.WARD_ROUND
        }.sortedBy { it.name }

        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            if (clinical.isNotEmpty()) {
                item {
                    Text(
                        "Clinical postings",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(clinical, key = { "clin-${it.id}" }) { subject ->
                    Surface(
                        onClick = { onPick(subject) },
                        modifier = Modifier.fillMaxWidth(),
                        tonalElevation = 0.dp
                    ) {
                        ListItem(
                            headlineContent = { Text(subject.name) },
                            supportingContent = { Text(subject.code) }
                        )
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
            if (others.isNotEmpty()) {
                item {
                    Text(
                        "Other subjects",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(others, key = { "oth-${it.id}" }) { subject ->
                    Surface(
                        onClick = { onPick(subject) },
                        modifier = Modifier.fillMaxWidth(),
                        tonalElevation = 0.dp
                    ) {
                        ListItem(
                            headlineContent = { Text(subject.name) },
                            supportingContent = { Text(subject.code) }
                        )
                    }
                }
            }
        }
    }
}
