package com.studytrack.india.presentation.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.StudentProfile
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSelectionScreen(
    onOnboardingComplete: () -> Unit,
    onNavigateToRestore: (() -> Unit)? = null,
    viewModel: ProfileSelectionViewModel = hiltViewModel()
) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.navigateToHome.collectLatest { onOnboardingComplete() }
    }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Welcome to StudyMetrics") }) }) { inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Let's set up your profile", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = ui.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Your name") },
                singleLine = true,
                isError = ui.nameError != null,
                supportingText = { ui.nameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Choose your stream", style = MaterialTheme.typography.titleMedium)

            ProfileCard(
                title = "Engineering / General College",
                subtitle = "Lecture + Practical · UGC 75% rule",
                icon = Icons.Outlined.School,
                selected = ui.selectedProfile == StudentProfile.ENGINEERING,
                onClick = { viewModel.onProfileSelected(StudentProfile.ENGINEERING) }
            )
            ProfileCard(
                title = "Medical (MBBS / BDS)",
                subtitle = "Theory + Practical + Clinical · NMC 75% per pillar",
                icon = Icons.Outlined.MedicalServices,
                selected = ui.selectedProfile == StudentProfile.MEDICAL,
                onClick = { viewModel.onProfileSelected(StudentProfile.MEDICAL) }
            )
            ui.profileError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = viewModel::onContinueClicked,
                enabled = ui.canContinue,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (ui.isSubmitting) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                else Text("Continue", fontWeight = FontWeight.SemiBold)
            }

            if (onNavigateToRestore != null) {
                TextButton(
                    onClick = onNavigateToRestore,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restore from backup instead")
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val border = if (selected)
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    else
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = border,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(36.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
