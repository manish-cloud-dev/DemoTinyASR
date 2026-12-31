package com.example.bhashatranscript.ui

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.bhashatranscript.model.SpeechLanguage

@Composable
fun RecognitionLanguageSelector(
    selected: SpeechLanguage,
    onSelected: (SpeechLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    TextButton(onClick = { expanded = true }) {
        Text("Language: ${selected.displayName}")
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false }
    ) {
        SpeechLanguage.entries.forEach { language ->
            DropdownMenuItem(
                text = { Text(language.displayName) },
                onClick = {
                    onSelected(language)
                    expanded = false
                }
            )
        }
    }
}
