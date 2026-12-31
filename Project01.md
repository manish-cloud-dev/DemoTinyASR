Build a complete, runnable Android speech-to-text app using Kotlin and Jetpack Compose, integrating TinyASR.

Before writing code, inspect TinyASR’s current official documentation and Android integration. Verify its Android APIs, supported languages, model formats and files, licensing, and build requirements. Do not invent APIs, dependencies, model names, capabilities, or version numbers. Cite the sources used. If TinyASR does not directly support a requirement, explain that and implement the closest practical fallback without overstating its capabilities.

App requirements:
- Support spoken Hindi and English.
- Display recognized speech in the language spoken: Hindi in Devanagari and English in Latin script. Do not translate.
- Provide automatic Hindi/English language detection and a manual language selector as a fallback.
- Explain limitations with language detection or Hindi-English code-switching. If detection or mixed-language recognition is unreliable, implement the best supported fallback.
- Use a simple chat-style interface with a large transcript area and a prominent microphone button to start and stop listening.
- Show partial recognition results while the user is speaking, then add finalized text to the transcript.
- Make the transcript scrollable. Let users select and copy text using Android’s standard text-selection behavior.
- Add a Clear Text control and ask for confirmation before clearing.
- Limit the full transcript to 2,000 words by default. Add a Settings gear with an editable word limit that users can increase. When the limit is reached, show a clear notice and preserve existing transcript text rather than silently discarding it.
- Process audio on-device where TinyASR supports it. Request microphone permission at runtime and handle denial gracefully.
- Keep audio capture and recognition work off the main UI thread. Stop recording and release audio/recognizer resources when listening stops or the screen is left.
- Include clear loading, listening, error, no-speech, and transcript-limit states.

Model selection and loading:
- Do not assume model files are bundled in the APK. Provide an in-app “Load model” option that opens Android’s system file picker so the user can select a Hindi or English TinyASR model file, including from Downloads.
- Use Android’s Storage Access Framework/system document picker. Do not request broad storage access just to select a model file.
- After selection, copy the model into the app’s private persistent storage, such as `filesDir/models`, rather than the temporary cache directory. Show copy/load progress and the selected model’s language and status.
- Support TinyASR model files distributed as `.gz` archives. If TinyASR’s verified Android integration requires an uncompressed model, decompress the selected archive on a background thread into the app’s private persistent model directory, then load the extracted file. Do not require users to install an extractor or manually extract the archive.
- Validate the selected or extracted file using TinyASR’s documented method before marking it ready. Handle cancellation, insufficient storage, copy or extraction errors, corrupt or incomplete archives, invalid files, and unsupported model formats with clear messages.
- Show extraction progress when appropriate. Keep a loaded model available across app restarts. Let users replace or remove it, and explain that app-private model files are removed if the app is uninstalled.
- Avoid loading a model again for every audio chunk. Manage model and recognizer resources appropriately.
- Verify TinyASR’s actual model formats, compression requirements, and loader APIs from its current documentation. Do not assume file extensions or claim that a model supports Hindi or English unless verified.

Deliver:
1. A brief architecture overview.
2. The complete Android Studio project structure.
3. Gradle configuration and dependencies, with versions verified against TinyASR’s current Android integration.
4. All Kotlin source files required to build and run the app.
5. The Android manifest and runtime microphone-permission handling.
6. The complete model-picking, copying, validation, optional decompression, loading, replacement, and removal implementation.
7. Instructions for obtaining Hindi and English model files and their licensing considerations.
8. Build and run instructions.
9. A concise list of verified capabilities, assumptions, and known limitations.

Ensure the code, file paths, Gradle configuration, model-loading and decompression implementation, and build instructions agree with one another. Do not leave essential integration steps as pseudocode or unexplained placeholders.
