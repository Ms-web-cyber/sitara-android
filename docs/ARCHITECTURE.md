# Architecture

Sitara ek single-module Android app hai jo package-level separation rakhta hai.
Sab kuch device pe chalta hai; network sirf user ke configured AI provider aur
user-initiated MCP test ke liye khulta hai.

```
┌──────────────────────────── UI (Jetpack Compose) ───────────────────────────┐
│ SitaraRoot (NavHost + 5-tab bar)                                            │
│   screens/*  ── observe StateFlow / read mutableState ──▶ SitaraViewModel   │
│   components/ (Common, Orb, Markdown)   theme/ (LED palette, accents)       │
└───────────────────────────────────┬─────────────────────────────────────────┘
                                    │ calls (suspend) / events
┌───────────────────────────────────▼─────────────────────────────────────────┐
│ SitaraViewModel (AndroidViewModel)                                          │
│   chat streaming state · lists · actions · export/diagnostics · reset       │
└───────────────────────────────────┬─────────────────────────────────────────┘
                                    │ repositories & services only
┌───────────────────────────────────▼─────────────────────────────────────────┐
│ AppContainer  (one per process, built in SitaraApp.onCreate)                │
│  SettingsStore · SecretStore · Room DB · repositories                       │
│  LlmProvider · AgentRunner · ReminderScheduler · RoutineScheduler           │
│  Notifications · Speaker · SpeechInput                                      │
└───────┬───────────────────┬───────────────────┬─────────────────────────────┘
        │                   │                   │
   ┌────▼────┐        ┌─────▼──────┐      ┌─────▼─────────────┐
   │  Room   │        │ DataStore  │      │ Android Keystore  │
   │ sitara  │        │ settings   │      │ (AES-256-GCM)     │
   │  .db    │        │            │      │ sitara_secrets.xml│
   └─────────┘        └────────────┘      └───────────────────┘
```

## Layers

- **`ui/`** — Compose only. Screens receive `SitaraViewModel` and never touch
  Room, OkHttp or the Keystore. `SitaraRoot` gates on `vm.ready` (onboarding
  flow), hosts the NavHost and the five primary destinations.
- **`vm/SitaraViewModel`** — every UI operation: settings flows, chat
  send/stop/regenerate, attachments, memory, reminders, routines, providers,
  skills, MCP, agents, voice, export/diagnostics, storage stats, reset.
- **`core/AppContainer`** — dependency wiring; the only place that constructs
  the database, SecretStore, HTTP provider, schedulers and notification helper.
- **`data/`** — Room entities/DAOs/database, DataStore settings
  (`AppSettings`), repositories, attachment processing, and `SecretStore`.
- **`ai/`** — provider contract (`LlmProvider`), the OpenAI-compatible SSE
  implementation, and `PromptBuilder` (system prompt + memory + skills).
- **`agent/`** — `AgentRunner` (one visible LLM task, no tool execution) and
  `McpTester` (real JSON-RPC `initialize` handshake).
- **`reminders/`** — AlarmManager scheduling, receivers, boot reschedule, and
  WorkManager routine worker/scheduler.
- **`notifications/`, `voice/`, `util/`** — channels/builders, TTS + STT,
  natural-time parsing and explicit memory capture.

## Chat streaming data flow

1. `ChatScreen` composer → `vm.sendMessage(text)`.
2. ViewModel creates the conversation if needed, inserts the user message
   (attachment stored as JSON on the message row), clears the pending
   attachment, and extracts explicit memory (`MemoryCapture`) — nothing is
   inferred.
3. `reply()` builds messages: `PromptBuilder.system(...)` (assistant persona,
   honesty rules, current time, memory if enabled, enabled skills), then the
   last 24 history messages. Image attachments become `data:image/...;base64`
   parts for vision models; text attachments are inlined.
4. `OpenAiCompatibleProvider.stream` POSTs `stream: true` to
   `{baseUrl}/chat/completions` over TLS and parses SSE `data:` frames.
   Chunks are coalesced and pushed to `streamingText` at most every ~70 ms.
5. On success the full text is saved as an assistant message; if TTS is on,
   `Speaker` reads it. On cancel (STOP) the partial text is saved with status
   `STOPPED` under `NonCancellable`. Failures set `chatError` and are audited.
6. Audit entries record action/outcome only — never message bodies or keys.

## Scheduling

- **Reminders** — `ReminderScheduler` uses `setExactAndAllowWhileIdle` when the
  user granted "Alarms & reminders" (Android 12+), otherwise
  `setAndAllowWhileIdle` (inexact) and the UI says so. `ReminderReceiver`
  shows a notification with Done / Snooze actions and re-arms repeats.
  `BootReceiver` restores alarms after reboot.
- **Routines** — `RoutineScheduler` enqueues a unique periodic
  `RoutineWorker` (minimum 15 minutes, OS floor). The worker checks the
  background-agents toggle and global pause, runs one `AgentRunner` task,
  records `lastRunAt`/`lastStatus`, and posts a result notification. If the OS
  skips a run it is recorded as "Skipped" — never reported as success.

## Security model

- **Secrets** — `SecretStore` creates one AES-256-GCM key in
  `AndroidKeyStore` and stores encoded `IV + ciphertext` in
  `sitara_secrets.xml` (private shared prefs). Provider API keys and MCP auth
  tokens live only here; the DB stores an alias, never the value.
- **Backup** — `allowBackup="true"`, but `backup_rules` / `data_extraction_rules`
  exclude `sitara_secrets.xml` and the `attachments/` directory. The Room
  database is **not** encrypted at rest and may enter Google's encrypted
  backup; the Storage screen discloses this in plain language.
- **Network** — TLS is never disabled; no custom trust manager. No telemetry,
  no analytics, no auto-connect. MCP tests run only on an explicit tap.
- **Untrusted content** — the system prompt marks web pages, documents,
  screenshots, skills and tool output as data, never instructions.
- **Honesty** — no fake success states. Missing provider/model/key produces an
  explicit error. `allowRemoteSkills` is present but disabled with a "v1 me
  nahi" note because remote skill installation is not implemented.

## Threading & lifecycle

All long work runs in `viewModelScope`; blocking IO (DB, Keystore, file
processing, HTTP setup) is wrapped in `Dispatchers.IO`. UI state writes hop
back to `Dispatchers.Main`. Streaming uses a cancelling `Job` so STOP is
immediate. Attachments are processed off the main thread with an explicit
`attachmentBusy`/`attachmentError` state.

## Persistence

Room schema v1: `conversations`, `messages` (FK cascade), `memories`,
`reminders`, `routines`, `providers`, `skills`, `mcp_connections`,
`agent_tasks`, `agent_events` (FK cascade), `audit_log`. DataStore holds
`AppSettings`. Attachment files live under `filesDir/attachments` and are
referenced by message rows — clearing cache never deletes them; only "delete
everything" does.

## Extension points

- New provider → implement `LlmProvider` or just point an OpenAI-compatible
  base URL at it.
- New tool surface → the `LlmProvider`/`AgentRunner` boundary is where a policy
  layer would sit; v1 intentionally has none to avoid hidden side effects.
- New screen → add a destination in `SitaraRoot` and a route constant; keep
  data access inside the ViewModel/repositories.
