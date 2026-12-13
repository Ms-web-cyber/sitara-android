# Third-party notices

Sitara is licensed under [AGPL-3.0](LICENSE). It builds on the components below,
each under its own license. Versions are pinned in
[`app/build.gradle.kts`](app/build.gradle.kts); the Gradle wrapper version is in
[`gradle/wrapper/gradle-wrapper.properties`](gradle/wrapper/gradle-wrapper.properties).

## Direct dependencies

| Component | How it's used | License |
| --------- | ------------- | ------- |
| [Kotlin](https://kotlinlang.org) 2.0.21 (stdlib, compose compiler plugin) | language + Compose compilation | Apache-2.0 |
| [Jetpack Compose](https://developer.android.com/jetpack/compose) (BOM 2024.12.01: ui, foundation, material3, material-icons-extended) | entire UI | Apache-2.0 |
| [AndroidX Core KTX](https://developer.android.com/jetpack/androidx) 1.15.0, [Activity Compose](https://developer.android.com/jetpack/androidx/releases/activity) 1.9.3, [Splash Screen](https://developer.android.com/jetpack/androidx/releases/core-splashscreen) 1.0.1 | activity glue, splash | Apache-2.0 |
| [Navigation Compose](https://developer.android.com/jetpack/androidx/releases/navigation) 2.8.5 | screen navigation | Apache-2.0 |
| [Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) 2.8.7 (runtime-compose, viewmodel-compose, process) | ViewModel + state collection | Apache-2.0 |
| [Room](https://developer.android.com/jetpack/androidx/releases/room) 2.6.1 (+ KSP compiler) | local database: chats, memory, reminders, routines, audit | Apache-2.0 |
| [DataStore Preferences](https://developer.android.com/jetpack/androidx/releases/datastore) 1.1.1 | app settings | Apache-2.0 |
| [WorkManager](https://developer.android.com/jetpack/androidx/releases/work) 2.10.0 | routine scheduling (periodic worker) | Apache-2.0 |
| [OkHttp](https://square.github.io/okhttp/) 4.12.0 | provider API calls (SSE streaming), MCP handshake test | Apache-2.0 |
| [kotlinx-coroutines-android](https://github.com/Kotlin/kotlinx.coroutines) 1.9.0 | async streaming + DB access | Apache-2.0 |
| [AndroidX Test / UI test manifest](https://developer.android.com/jetpack/androidx/releases/test) (debug only) | Compose preview/testing | Apache-2.0 |

## Platform APIs (no bundling)

- **Android Keystore** (`AndroidKeyStore`) — AES-256-GCM key encryption for API
  keys (`SecretStore`). Provided by the OS, not a bundled library.
- **SpeechRecognizer / TextToSpeech** — on-device STT/TTS via system engines.
- **AlarmManager, WorkManager, NotificationManager** — OS scheduling and alerts.

## Fonts

UI uses the system default and monospace typefaces only
(`FontFamily.SansSerif` / `FontFamily.Monospace`). No font files are bundled,
so no font license applies.

## Not bundled (fetched at runtime, by the user's choice)

- Model responses come from whichever OpenAI-compatible endpoint the user
  configures (OpenAI, OpenRouter, Groq, Gemini, Ollama, LM Studio, …). No model
  weights ship in the APK; each provider's terms apply to the user's own key.
- MCP endpoints are user-supplied URLs; only an `initialize` handshake test is
  performed, and only when the user taps "Test".

## Full dependency list

To see every dependency including transitive ones:

```bash
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
```
