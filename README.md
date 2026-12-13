# SITARA

**Ek honest, local-first AI assistant jo aapke phone pe rehta hai.**

Sitara ek native Android app hai — Kotlin + Jetpack Compose + Material 3 — jo aapke
apne OpenAI-compatible AI provider se baat karta hai. Aapki chats, memory, reminders,
routines aur keys sirf aapke device pe rehti hain. Koi account nahi, koi server nahi,
koi silent telemetry nahi.

> Design language Roamies (AGPL-3.0) se inspired hai — deep teal canvas, mint LED
> glow, dot-matrix companion orb. Roamies ka koi code ya asset copy nahi kiya gaya;
> Sitara ek independent reimplementation hai. Details: `NOTICE`.

## Download

Ready APK (debug-signed, sideload ke liye):

**[⬇ Sitara v1.0.0 APK](https://github.com/Ms-web-cyber/sitara-android/releases/latest)**

Har `main` push pe GitHub Actions fresh debug APK build karta hai
(`Build APK` workflow). APK artifacts run page pe bhi milte hain.

---

## Kya hai, kya nahi

**Hai:**

- **Streaming chat** — SSE token-by-token replies, user-configured providers
  (OpenAI, OpenRouter, Groq, Gemini compat, Ollama, LM Studio, custom base URL).
- **Encrypted keys** — API keys Android Keystore se AES-256-GCM encrypted
  `sitara_secrets.xml` me rehti hain (backup me excluded).
- **Memory** — facts aur preferences jo aap explicitly "remember this" bolo tabhi
  save hote hain. Kuch bhi silently infer nahi hota.
- **Reminders** — exact alarms (Android 12+ permission ke saath) ya inexact
  fallback; repeat rules (daily, weekdays, every N minutes/hours).
- **Routines** — WorkManager periodic tasks jo enabled skill/prompt ko schedule
  interval pe chalate hain (minimum 15 min — Android OS limit).
- **Skills** — local instruction packs (name + description + instructions) jo
  system prompt me inject hote hain. Koi code execute nahi hota.
- **MCP connections** — HTTP/SSE endpoints ka real `initialize` handshake test.
  Tool calling v1 me nahi.
- **Agents** — queued/running background LLM tasks with a visible timeline and
  audit trail. Background execution user toggle ke bina kabhi nahi chalta.
- **Voice** — Android SpeechRecognizer (STT) + TextToSpeech (TTS), system voice.
- **Safety & audit** — har sensitive action ek local audit log me jata hai
  (Safety screen me readable). Remote skill install, arbitrary code execution,
  aur silent network calls: nahi hote, aur screen ye honestly batati hain.
- **Backup-aware** — `allowBackup="true"` lekin secrets aur attachments excluded;
  Room database encrypted nahi hai aur Google backup me ja sakta hai — Storage
  screen par ye disclosure likhi hai.

**Nahi hai (v1):**

- Koi account / signup / Sitara server.
- Koi fake action — agar provider set nahi hai, chat ye sach kehti hai:
  *"Koi AI provider set nahi hai."*
- Remote skill install ya MCP tool execution (toggle disabled hai, honest note ke saath).
- Arbitrary code / shell execution.
- APK ke andar, logs me, ya exports me API keys.

---

## Build

**Requirements:** JDK 17, Android Studio (ya SDK 35 command line), Internet
(dependencies ke liye).

```bash
# Android Studio me project kholo, ya:
./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/
./gradlew assembleRelease      # release (minify off by default)
```

- `compileSdk` / `targetSdk` 35, `minSdk` 26
- AGP 8.7.3 · Kotlin 2.0.21 · Compose BOM 2024.12.01
- Room 2.6.1 (KSP) · WorkManager 2.10.0 · OkHttp 4.12.0

> Is environment me Android SDK nahi hai, is liye yahan compile nahi hua —
> source PC/Android Studio me build karega.

## Pehli baar

1. App kholo → onboarding (naam, assistant naam, theme, permissions).
2. **Settings → Models & Providers** me apna provider add karo:
   base URL, model name, API key. "Test" ek real ping bhejta hai.
3. Chat kholo — ab streaming replies chalengi.

Local providers (Ollama / LM Studio) ke liye API key optional hoti hai.

## Project layout

```
app/src/main/java/com/sitara/assistant/
├── SitaraApp.kt            # Application → AppContainer
├── MainActivity.kt         # single activity
├── core/AppContainer.kt    # dependency wiring
├── data/
│   ├── db/                 # Room: entities, DAOs, database
│   ├── prefs/              # DataStore settings (AppSettings)
│   ├── repo/               # repositories + attachment processing
│   └── secure/             # SecretStore (Keystore AES-256-GCM)
├── ai/                     # LlmProvider, OpenAiCompatibleProvider (SSE), PromptBuilder
├── agent/                  # AgentRunner, McpTester
├── reminders/              # reminders (AlarmManager) + routines (WorkManager)
│                           #   ReminderScheduler/Receiver, BootReceiver,
│                           #   RoutineScheduler/RoutineWorker
├── notifications/          # channels + builders
├── voice/                  # Speaker (TTS), SpeechInput (STT)
├── util/                   # TimeParser, MemoryCapture
├── vm/SitaraViewModel.kt   # sabhi UI state + operations
└── ui/
    ├── SitaraRoot.kt       # NavHost + 5-tab bottom bar
    ├── theme/              # LED palette, accents, typography
    ├── components/         # Common.kt, Orb.kt (dot-matrix), Markdown.kt
    └── screens/            # 15 screens
```

## Docs

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — layers, data flow, streaming path.
- [`docs/FEATURE_PARITY.md`](docs/FEATURE_PARITY.md) — spec ke against kya hai / kya nahi.
- `NOTICE` — attribution aur reimplementation disclaimer.

## License

[AGPL-3.0](LICENSE). Third-party dependencies: `THIRD_PARTY_NOTICES.md`.
