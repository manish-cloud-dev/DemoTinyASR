package com.example.bhashatranscript.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import android.net.Uri

@Composable
fun rememberModelDocumentPicker(
    onSelected: (Uri) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> if (uri != null) onSelected(uri) }
    )

    return remember(launcher) {
        { launcher.launch(arrayOf("*/*")) }
    }
}
