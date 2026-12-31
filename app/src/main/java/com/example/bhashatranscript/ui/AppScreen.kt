package com.example.bhashatranscript.ui

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bhashatranscript.SpeechViewModel
import com.example.bhashatranscript.audio.rememberMicrophonePermission
import com.example.bhashatranscript.data.ModelPreferences
import com.example.bhashatranscript.data.ModelRepository
import com.example.bhashatranscript.data.TinyAsrController
import com.example.bhashatranscript.data.VadModelRepository
import com.example.bhashatranscript.model.SpeechLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AppScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel = remember { SpeechViewModel() }
    val modelsDir = remember(context) { File(context.filesDir, "models") }
    val preferences = remember(context) { ModelPreferences(context) }
    val asrRepository = remember(context, modelsDir) {
        ModelRepository(context.contentResolver, modelsDir)
    }
    val vadRepository = remember(context, modelsDir) {
        VadModelRepository(context.contentResolver, modelsDir)
    }

    var asrFile by remember { mutableStateOf(preferences.asrModel(modelsDir)) }
    var vadFile by remember { mutableStateOf(preferences.vadModel(modelsDir)) }
    var modelReady by remember { mutableStateOf(false) }
    var listening by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Load both models to begin.") }
    var showModels by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var pickVad by remember { mutableStateOf(false) }

    val controller = remember {
        TinyAsrController(object : TinyAsrController.Listener {
            override fun onStatus(message: String) {
                statusText = message
                if (message.startsWith("Model ready:")) modelReady = true
            }

            override fun onPartial(text: String) {
                viewModel.showPartial(text)
            }

            override fun onFinal(text: String) {
                viewModel.appendFinal(text)
            }

            override fun onError(message: String) {
                statusText = message
                listening = false
            }
        })
    }

    DisposableEffect(controller) {
        onDispose { controller.close() }
    }

    val pickDocument = rememberModelDocumentPicker { uri: Uri ->
        scope.launch {
            busy = true
            statusText = "Importing model…"
            try {
                val file = withContext(Dispatchers.IO) {
                    if (pickVad) vadRepository.importVadModel(uri)
                    else asrRepository.importAsrModel(uri)
                }
                if (pickVad) {
                    vadFile = file
                    preferences.saveVadModel(file)
                } else {
                    asrFile = file
                    preferences.saveAsrModel(file)
                }
                statusText = "Model imported."
            } catch (e: Exception) {
                statusText = e.message ?: "Model import failed."
            } finally {
                busy = false
            }
        }
    }

    val requestMicrophone = rememberMicrophonePermission { granted ->
        if (!granted) {
            statusText = "Microphone permission was not granted."
        } else if (modelReady) {
            controller.startListening(viewModel.selectedLanguage)
            listening = true
        } else {
            statusText = "Load both models before starting."
        }
    }

    LaunchedEffect(asrFile, vadFile) {
        modelReady = false
        if (asrFile != null && vadFile != null) {
            statusText = "Loading models…"
            controller.loadModels(asrFile!!, vadFile!!)
        }
    }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bhasha Transcript", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { showSettings = true }) { Text("Settings") }
            }

            Text("ASR: ${asrFile?.name ?: "Not loaded"}")
            Text("VAD: ${vadFile?.name ?: "Not loaded"}")

            Text("Language")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeechLanguage.values()
                    .filter { it != SpeechLanguage.AUTO }
                    .forEach { language ->
                        FilterChip(
                            selected = viewModel.selectedLanguage == language,
                            onClick = { viewModel.setLanguage(language) },
                            label = { Text(language.displayName) }
                        )
                    }
            }

            Surface(Modifier.weight(1f).fillMaxWidth(), tonalElevation = 2.dp) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    Text(viewModel.transcript.ifBlank { "Your transcript will appear here." })
                    if (viewModel.partialText.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(viewModel.partialText, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            Button(
                onClick = { showModels = true },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Manage models") }

            Button(
                onClick = {
                    if (listening) {
                        controller.stopListening()
                        listening = false
                    } else {
                        requestMicrophone()
                    }
                },
                enabled = modelReady && !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (listening) "Stop listening" else "Start listening") }

            Text(statusText)
        }
    }

    if (showModels) {
        AlertDialog(
            onDismissRequest = { showModels = false },
            title = { Text("On-device models") },
            text = {
                ModelScreen(
                    asrModelName = asrFile?.name,
                    vadModelName = vadFile?.name,
                    isLoading = busy,
                    progress = null,
                    statusText = statusText,
                    onPickAsrModel = { pickVad = false; pickDocument() },
                    onPickVadModel = { pickVad = true; pickDocument() },
                    onRemoveAsrModel = {
                        asrFile?.let {
                            asrRepository.removeModel(it.name)
                            preferences.clearAsrModel()
                        }
                        asrFile = null
                        modelReady = false
                    },
                    onRemoveVadModel = {
                        vadFile?.let {
                            asrRepository.removeModel(it.name)
                            preferences.clearVadModel()
                        }
                        vadFile = null
                        modelReady = false
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showModels = false }) { Text("Done") }
            }
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Settings") },
            text = { Text("Transcript word limit: ${viewModel.wordLimit}") },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) { Text("Done") }
            }
        )
    }
}
