package com.studytrack.india.presentation.subject

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbbsQuickAddSheet(
    onDismissRequest: () -> Unit,
    onCompleted: (inserted: Int, skipped: Int) -> Unit,
    viewModel: MbbsQuickAddViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is MbbsQuickAddEvent.Completed -> onCompleted(event.inserted, event.skipped)
                MbbsQuickAddEvent.NotApplicable -> onDismissRequest()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        QuickAddSheetContent(
            state = state,
            onToggleTemplate = viewModel::onToggleTemplate,
            onSelectAll = viewModel::onSelectAll,
            onClearSelection = viewModel::onClearSelection,
            onSubmit = viewModel::onSubmit,
            onCancel = onDismissRequest
        )
    }
}

@Composable
private fun QuickAddSheetContent(
    state: MbbsQuickAddUiState,
    onToggleTemplate: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text("Quick add from MBBS curriculum", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.phase?.displayName ?: "No medical phase on the active period",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            !state.isApplicable -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Open this sheet when a medical period with an MBBS phase is active.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            state.items.isEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No curriculum entries defined for this phase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onSelectAll, enabled = state.canSelectAll) {
                        Text("Select all")
                    }
                    TextButton(onClick = onClearSelection, enabled = state.canClear) {
                        Text("Clear")
                    }
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(state.items, key = { it.template.code }) { item ->
                        TemplateRow(
                            item = item,
                            onToggle = { onToggleTemplate(item.template.code) }
                        )
                    }
                }
            }
        }

        state.errorMessage?.let { msg ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
            }
            TextButton(onClick = onCancel, enabled = !state.isSubmitting) {
                Text("Cancel")
            }
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onSubmit, enabled = state.canSubmit) {
                Text(if (state.selectedCount > 0) "Add ${state.selectedCount}" else "Add")
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TemplateRow(
    item: MbbsQuickAddUiState.TemplateItem,
    onToggle: () -> Unit
) {
    val containerColor =
        if (item.alreadyAdded) MaterialTheme.colorScheme.surfaceVariant
        else MaterialTheme.colorScheme.surface
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isSelected || item.alreadyAdded,
                onCheckedChange = { onToggle() },
                enabled = !item.alreadyAdded
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.template.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = buildString {
                        append(item.template.code)
                        append(" • ")
                        append(item.template.classType.displayName)
                        append(" • ")
                        append("${item.template.credits} credits")
                        item.template.department?.let { dept ->
                            append(" • ")
                            append(dept)
                        }
                        if (item.alreadyAdded) append(" • Already added")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
