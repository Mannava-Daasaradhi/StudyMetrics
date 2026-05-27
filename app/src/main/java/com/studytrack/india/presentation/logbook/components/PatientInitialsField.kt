package com.studytrack.india.presentation.logbook.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.studytrack.india.core.util.LogbookConstants

@Composable
fun PatientInitialsField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorText: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { fresh ->
            val capped = if (fresh.length > LogbookConstants.MAX_PATIENT_INITIALS_LENGTH) {
                fresh.take(LogbookConstants.MAX_PATIENT_INITIALS_LENGTH)
            } else fresh
            onValueChange(capped)
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text("Patient initials *") },
        singleLine = true,
        isError = isError,
        supportingText = {
            Text(errorText ?: LogbookConstants.PATIENT_INITIALS_HELPER)
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Next
        )
    )
}
