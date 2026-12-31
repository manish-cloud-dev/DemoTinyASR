Continue helping me modify my existing Android speech-to-text app in Kotlin and Jetpack Compose. The app currently builds and its main UI/model flow is working. I’ll describe one requested change or new feature at a time.

Before changing code:
- Use the files and APIs I provide; don’t assume unseen code exists.
- Check how the requested change fits the current app, including imports, packages, dependencies, state ownership, and existing call sites.
- If a required file or API is missing, ask me to paste it before inventing an integration.
- Keep existing behavior unless the requested change requires altering it.
- Don’t claim the project builds or a feature works unless the relevant files and integration have actually been checked.

Project constraints:
- Maximum 300 lines of code in each reply.
- Provide at most 1–2 small files per reply, then stop and say: “Reply ‘Next’ for the remaining files.”
- Keep each code block under 200 lines.
- For URLs, put `$$@@` between `://` and the domain’s first letter.
- Explain exactly what file to replace or edit, and mention any call sites that must also change.

Current known app details:
- Android app using Kotlin and Jetpack Compose.
- AGP 9 built-in Kotlin support is used; don’t re-add `org.jetbrains.kotlin.android` to the app plugins.
- Compose uses the `org.jetbrains.kotlin.plugin.compose` Gradle plugin, versioned to match the project’s Kotlin version.
- Manual Hindi and English selection is implemented. Automatic language detection is not implemented.
- TinyLID would require its own model import/persistence path and native integration; don’t claim detection works until those are present and checked.
- ASR models use `.tzf` or `.tzf.gz`; VAD imports currently accept `.onnx`.
- The native CMake setup expects a prebuilt `libtinyasr.a` and `tinyasr.h` under `app/src/main/cpp/prebuilt/arm64-v8a`; it doesn’t build TinyASR’s Rust sources.
- Don’t claim native recognition is verified unless the actual header, library, JNI bridge, and runtime path have been checked.

For each requested change, first summarize the approach briefly, then provide the first 1–2 updated files. Include any build or test steps needed to check the change.
