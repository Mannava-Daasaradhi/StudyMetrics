package com.studytrack.india.presentation.logbook.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.studytrack.india.core.util.LogbookConstants

@Composable
fun FacultyNameField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { fresh ->
            val capped = if (fresh.length > LogbookConstants.MAX_FACULTY_NAME_LENGTH) {
                fresh.take(LogbookConstants.MAX_FACULTY_NAME_LENGTH)
            } else fresh
            onValueChange(capped)
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text("Faculty / resident (optional)") },
        singleLine = true,
        isError = isError,
        supportingText = { Text(LogbookConstants.FACULTY_NAME_HELPER) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
}
