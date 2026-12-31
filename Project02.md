Continue building my Android 16 speech-to-text app in Kotlin and Jetpack Compose. Follow these constraints:
- Maximum 300 lines of code total per reply.
- Provide only 1–2 small files per reply, then stop and say: “Reply ‘Next’ for the remaining files.”
- Keep each code block under 200 lines.
- For any URL in your response, put `$$@@` between `://` and the domain’s first letter.
- Do not claim the project builds or works until the complete native integration and all files are actually present and checked.

Important: Before adding files, audit and correct the prior installments. Several pieces are incomplete or may be wrong:
- Research the current official TinyASR repository, API/header, Android build support, model formats/files, language identifiers, license, and build requirements. Cite what you verify. Do not rely on earlier claims or citations without checking them.
- The Kotlin `TinyAsrEngine` defines a custom JNI interface, but no matching JNI C++ or Rust implementation or native library has been provided. The official project is Rust with a C API; establish a real Android build/link plan, or explain the limitation and implement the closest viable fallback without misrepresenting it.
- Recheck all Gradle, Kotlin, Compose, AGP, Gradle-wrapper, CMake, and SDK versions. Prior replies used AGP `9.5.3`, Kotlin `2.5.0`, Gradle `9.6.0`, Compose BOM `2026.04.01`, Activity Compose `1.12.3`, and CMake `3.31.6`; verify before retaining. The wrapper URL in the prior snippet contains `$$@@`, which must be removed in the actual local file for Gradle to download it.
- Model import code handles ASR `.tzf`/`.tzf.gz` and VAD `.onnx` separately, but the UI/wiring, model validation/loading, extraction progress, error handling, persistence, replacement, removal, and restart restoration are unfinished.
- Automatic language detection is not implemented. The controller currently rejects `AUTO`; don’t claim detection works until a verified detector and its model/API are integrated. Preserve manual Hindi/English selection and explain code-switching limitations.
- The app UI is currently a shell: its buttons are no-ops, permission handling and dialogs are not wired, transcript persistence/limit behavior is not connected, and partial/final recognition isn’t connected to the UI.
- Verify code consistency and fix compile errors before proceeding. In particular, ensure JNI declarations match the actual native bridge, and ensure the app module has all required dependencies and project files.

Files already shown in the earlier conversation:
- Root: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`
- App: `app/build.gradle.kts`, `proguard-rules.pro`, `src/main/AndroidManifest.xml`
- Native placeholder tree: `src/main/cpp/CMakeLists.txt`, `tinyasr_jni.cpp` (not yet provided)
- Kotlin so far: `MainActivity.kt`, `SpeechViewModel.kt`, `audio/AudioRecorder.kt`, `audio/MicrophonePermission.kt`, `data/AppModels.kt` is actually under `model/AppModels.kt`, `data/TinyAsrEngine.kt`, `data/TinyAsrEventParser.kt`, `data/TinyAsrController.kt`, `data/ModelRepository.kt`, `data/VadModelRepository.kt`, `data/ModelPreferences.kt`, `data/TranscriptStore.kt`, `data/LanguagePreferences.kt`, `ui/AppScreen.kt`, `ui/ModelScreen.kt`, `ui/SettingsDialog.kt`, `ui/ModelPicker.kt`, `ui/ClearTranscriptDialog.kt`, `ui/RecognitionLanguageSelector.kt`, and theme files `Color.kt`, `Type.kt`, `Theme.kt`.
- Resources shown: `strings.xml`, `themes.xml`, `values-v31/themes.xml`, `colors.xml`, `drawable/ic_launcher_foreground.xml`, and adaptive launcher icons `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml`.

Potential compile concern: the earlier project tree places `AppModels.kt` under `model/`, consistent with the package currently used by Kotlin files. Check all paths/package declarations carefully.

Continue incrementally, starting with a technical audit and the next essential, verifiable integration step. Do not repeat the project tree unless needed.```
