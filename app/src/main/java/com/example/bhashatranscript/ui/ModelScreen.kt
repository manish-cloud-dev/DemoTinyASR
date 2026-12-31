package com.example.bhashatranscript.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ModelScreen(
    asrModelName: String?,
    vadModelName: String?,
    isLoading: Boolean,
    progress: Float?,
    statusText: String,
    onPickAsrModel: () -> Unit,
    onPickVadModel: () -> Unit,
    onRemoveAsrModel: () -> Unit,
    onRemoveVadModel: () -> Unit
) {
    Surface {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("On-device models")
            Text("Speech model: ${asrModelName ?: "Not selected"}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onPickAsrModel, enabled = !isLoading) {
                    Text(if (asrModelName == null) "Load model" else "Replace")
                }
                if (asrModelName != null) {
                    OutlinedButton(onClick = onRemoveAsrModel, enabled = !isLoading) {
                        Text("Remove")
                    }
                }
            }

            Text("VAD model: ${vadModelName ?: "Not selected"}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onPickVadModel, enabled = !isLoading) {
                    Text(if (vadModelName == null) "Load VAD model" else "Replace")
                }
                if (vadModelName != null) {
                    OutlinedButton(onClick = onRemoveVadModel, enabled = !isLoading) {
                        Text("Remove")
                    }
                }
            }

            if (isLoading) {
                if (progress == null) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text(statusText)
            Text("Private model files are removed when this app is uninstalled.")
        }
    }
}
