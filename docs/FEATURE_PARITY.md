# Feature parity

Ye matrix `Roamies_Android.txt` spec ke sections ke against Sitara ki actual
state batata hai. Status values:

- **Port** — feature seedha implement hai.
- **Reimplement** — concept same, Android-native tarike se naya likha gaya.
- **Substitute** — Android pe possible nahi tha, is liye ek honest alternative.
- **Deferred** — v1 me nahi; UI me fake nahi dikhaya, saaf note hai.

Koi bhi ✅ sirf tab hai jab wo kaam karta hai. Placeholder success messages,
hardcoded demo data ya nonfunctional menu items nahi hain.

## A. Companion / Roamie

| Requirement | Status | Notes |
| --- | --- | --- |
| Animated orb, states idle / listening / thinking / speaking / working / waiting / error / sleeping | **Reimplement** | `ui/components/Orb.kt` — Canvas dot-matrix orb, 3 styles (`orb`, `pixel`, `ring`), accent-linked color, `reduceMotion` respected |
| Configurable appearance, size, animation intensity | **Reimplement** | Companion + Appearance screens: style, size slider, animation slider, reduce-motion toggle |
| In-app floating assistant panel | **Reimplement** | 5-tab bottom nav + Home companion hero + chat; no floating overlay |
| SYSTEM_ALERT_WINDOW overlay bubble | **Deferred** | Overlay permission, drag-bounds and separate UI window add real risk; not requested for v1. Persistent in-app companion is the substitute |
| Desktop cursor-following | **Not applicable** | Phone pe cursor nahi; UI me claim nahi kiya |

## B. Chat and conversation

| Requirement | Status | Notes |
| --- | --- | --- |
| Streaming replies | **Port** | SSE `data:` parsing, chunk coalescing ~70 ms, `streamingText` |
| Stop generation | **Port** | Cancels job; partial saved as `STOPPED` under `NonCancellable` |
| Regenerate | **Port** | Deletes messages after last user turn, re-streams |
| Copy | **Port** | Per-message copy + code-block copy button |
| Share | **Deferred** | No share sheet wired; absent (no dead button) |
| Edit / resend | **Deferred** | Not implemented; composer edit of old turns absent |
| History, search, delete | **Partial** | History + rename + delete + per-chat message delete. Global chat search absent |
| Markdown: headings, lists, code, links, quotes, tables, rules | **Port** | `ui/components/Markdown.kt`, inline bold/italic/code/strikethrough |
| Context indicator | **Partial** | Prompt includes last 24 messages + memory/skills; no per-message context inspector |
| Attach images / documents via picker | **Port** | SAF `OpenDocument`; images → base64 data URL, PDFs/text → extracted text |
| Upload / processing progress & failures | **Port** | `attachmentBusy`, `attachmentError`, size caps, error text |
| Conversation export | **Port** | JSON via `CreateDocument` (no secrets) |
| Conversation deletion controls | **Port** | Delete chat + delete-all from Privacy |

## C. Voice

| Requirement | Status | Notes |
| --- | --- | --- |
| Push-to-talk, visible listening, transcript preview, cancel, submit | **Port** | `SpeechInput` + Chat/Voice screen states |
| Spoken replies toggle, rate, pitch | **Port** | `Speaker` (TTS), settings sliders; volume OS ke through |
| Voice selection | **Deferred** | System default voice; no engine picker |
| User-configured voice provider (Fish/Gemini) | **Deferred** | Not implemented; no fake claim |
| Permission denial, offline, no-match, unavailable-language handling | **Port** | Error-code mapping to human messages |
| No continuous mic / no wake word | **Port** | `listenOnce` only; mic off until button press |

## D. AI providers and models

| Requirement | Status | Notes |
| --- | --- | --- |
| Provider abstraction | **Port** | `LlmProvider` interface + `OpenAiCompatibleProvider` |
| OpenAI, OpenRouter, Groq, Gemini compat, Ollama, LM Studio, custom | **Port** | Presets in Providers screen (base URL + model), one generic client |
| Sign-in flows | **Deferred** | API key only; no OAuth flows |
| Model selection | **Port** | Model string per provider; default provider switch |
| Temperature / effort / context options | **Deferred** | Not exposed; provider defaults used |
| Real credential test + state + last test | **Port** | `testProvider` does a live request; stores ok/message/time |
| Keystore-backed secrets, never logged/exported | **Port** | `SecretStore`; export omits keys; audit omits keys |
| No key in source/resources/BuildConfig/APK | **Port** | Verified by inspection; nothing bundled |

## E. Memory

| Requirement | Status | Notes |
| --- | --- | --- |
| User-visible facts / commitments / preferences | **Port** | Kinds `FACT`, `COMMITMENT`, `PREFERENCE` |
| Add, edit, search, pin, forget one, forget all, pause | **Port** | Memory screen + `memoryEnabled` toggle |
| Provenance / time | **Partial** | `createdAt` + `source` shown; capture source is explicit chat/manual only |
| Separate from chat history | **Port** | Own table, own screen |
| Local by default, encrypt sensitive at rest | **Partial** | Local Room (not encrypted at rest); keys encrypted, memory not. Disclosed in Storage |
| Never infer/save sensitive facts without consent | **Port** | Only `MemoryCapture` patterns ("remember…", "yaad rakho…") save; verbatim |

## F. Reminders and routines

| Requirement | Status | Notes |
| --- | --- | --- |
| One-time + repeating reminders, natural language + editable fields | **Port** | `TimeParser` (baje, daily, weekdays, every N min/hours), editable dialog |
| AlarmManager/WorkManager + exact-alarm limits explained | **Port** | Exact when permitted, else inexact with visible note + settings shortcut |
| Notification actions: complete, snooze, dismiss, open | **Port** | Done, Snooze, open; swipe dismiss |
| Routine list, enable/disable, edit, run now, last run, next run, logs, delete | **Partial** | List, enable, run-now, last run/status, delete; in-place edit and run-history log absent |
| Transparent, cancellable, battery/network constraints | **Partial** | Global pause + background toggle + OS WorkManager constraints; per-task cancel from Agent screen |
| Recover safely, show actual status, never pretend | **Port** | Worker marks "Skipped" when toggles off; status strings are real |

## G. Skills, agents, MCP

| Requirement | Status | Notes |
| --- | --- | --- |
| Skills browser/list, inspect, update, uninstall | **Partial** | Create / enable / delete / inspect; manual authoring only |
| Install from trusted source / confirmation | **Deferred** | No remote install; `allowRemoteSkills` disabled with honest note |
| Sandbox, never execute downloaded code | **Port** | Skills are instruction text only — no code path exists |
| Background agents: create, status, progress, outputs, stop, audit | **Port** | Agent screen with timeline, stop, output; progress is coarse (15/100) |
| Approval request flow | **Deferred** | No tool execution means no approval prompt needed in v1 |
| MCP add/edit/test/disable/remove, show data sent | **Partial** | Add/test/disable/remove + transport + URL shown; edit absent; no capability listing |
| Supported MCP transports, Android limitations documented | **Partial** | HTTP/SSE `initialize` handshake; no stdio; no tool calls |
| No auto-connect / no data without consent | **Port** | Test only on tap; disabled by default |

## H. Visual intelligence / answer cards

| Requirement | Status | Notes |
| --- | --- | --- |
| Structured cards (diagrams, charts, timelines, maps, quizzes, math) | **Deferred** | Only Markdown (incl. tables, code, quotes) renders. No fake card types |
| Interactive quizzes | **Deferred** | Not implemented |
| 3D content + fallback | **Deferred** | Not implemented; no claim |
| Never fabricate citations/images/routes | **Port** | System prompt forbids invented facts/sources |

## I. Screen understanding and guided help

| Requirement | Status | Notes |
| --- | --- | --- |
| MediaProjection consent + capture indicator + one-shot | **Deferred** | Not implemented; no capture permission in manifest |
| Explain what is captured/sent before sending | **Not applicable** | Feature absent, so nothing is captured or sent |
| OCR / screenshot analysis | **Deferred** | Not implemented |
| Guided steps with annotated screenshots | **Deferred** | In-app numbered text steps only |
| AccessibilityService control | **Deferred** | Not declared/used — no stealth control possible |
| Deep links / intents instead of app control | **Partial** | "Open settings"-type intents for exact alarms/notifications; no broader app control |

## J. Safety and approvals

| Requirement | Status | Notes |
| --- | --- | --- |
| Default-deny for destructive/external actions | **Port** | No tool layer exists to invoke them; delete actions are explicit user taps |
| Central policy/permission layer | **Deferred** | v1 has no tool invocation surface; the `LlmProvider`/`AgentRunner` seam is the future home |
| Confirm before irreversible side effects | **Port** | Delete chat, delete memory, delete-all dialogs |
| File preview/diff before edit | **Not applicable** | App never edits user files |
| Allow/deny/once/always + revocation | **Deferred** | No approvals needed yet |
| Global pause/stop for agents | **Port** | `agentsPaused` + per-task stop |
| Audit log with redaction | **Port** | timestamp, actor, action, decision, outcome, short detail (no bodies/keys) |
| No arbitrary shell | **Port** | No shell path in code |

## K. Settings and panel

| Requirement | Status | Notes |
| --- | --- | --- |
| Sections: Home/Activity, Memory, Abilities, Model, Appearance, Voice, Safety, Privacy, Storage, About | **Port** | Reached from Settings hub + tabs |
| Settings search | **Deferred** | Hub list only |
| Reset-to-default with confirmation | **Port** | `settings.reset()` behind confirm |
| Import/export settings without secrets | **Partial** | Export JSON includes chats/memory/reminders/routines/providers (sans keys); import absent |
| Clear data controls | **Port** | Clear cache (keeps attachments), delete everything |
| Local diagnostics, redacted | **Port** | Diagnostics text built on-device; keys/tokens omitted |

## Required screens

| # | Screen | Status |
| --- | --- | --- |
| 1 | Splash / init (no fake delay) | **Port** — system splash, `vm.ready` gate |
| 2 | First-run onboarding (privacy, permissions, companion, provider hint) | **Port** |
| 3 | Home dashboard (orb, greeting, quick actions, recents, due reminders, running agents) | **Port** |
| 4 | Chat (streaming, composer, attachments, voice, stop, markdown) | **Port** |
| 5 | Companion customization | **Port** |
| 6 | Memory | **Port** |
| 7 | Abilities hub (Skills / Agents / Connections / Routines) | **Port** — one scroll hub linking sub-screens |
| 8 | Agent task detail (status, timeline, output, stop) | **Port** — progress is coarse |
| 9 | Models & providers | **Port** |
| 10 | Voice settings | **Port** |
| 11 | Reminders + routines | **Port** |
| 12 | Safety center (permissions, audit, global pause) | **Port** |
| 13 | Privacy center (data map, export, delete, provider disclosure) | **Port** |
| 14 | Appearance & behavior | **Port** |
| 15 | Storage & diagnostics | **Port** |
| 16 | About / licenses / notices / version | **Port** |

## Data model

| Spec entity | Implemented as |
| --- | --- |
| Conversation, Message, Attachment | `ConversationEntity`, `MessageEntity` (+ `attachmentJson`) |
| MemoryFact, Commitment | `MemoryEntity` (`kind`) |
| Reminder, Routine, RoutineRun | `ReminderEntity`, `RoutineEntity` (`lastRunAt`/`lastStatus`; no separate run table) |
| AgentTask, AgentEvent, AgentOutput | `AgentTaskEntity`, `AgentEventEntity`, output column |
| Skill, SkillInstallRecord | `SkillEntity` (no install record — no remote install) |
| MCPConnection, ToolCapability | `McpConnectionEntity` (no capability listing) |
| ProviderConfig, ModelConfig | `ProviderEntity` + `SecretStore` alias (no model config table) |
| UserApproval, PermissionGrant, AuditEvent | `AuditEntity` only (no approvals — no tool layer) |
| CompanionAppearance, AppSettings | `AppSettings` in DataStore (no separate appearance table) |

Room v1, no migrations yet (fresh install). DataStore holds preferences.

## Agent interfaces from spec

| Spec interface | Sitara |
| --- | --- |
| `LLMProvider` (capabilities/models/stream/validate) | `LlmProvider.stream/complete/test` (no capabilities/models listing) |
| `SpeechInput` | `voice/SpeechInput` (listenOnce/cancel/stop) |
| `SpeechOutput` | `voice/Speaker` (speak/stop, rate/pitch) |
| `MemoryRepository` (search/add/update/forget) | `data/repo/MemoryRepository` |
| `ToolRegistry` / `ApprovalManager` | **Absent by design** in v1 |
| `RoutineScheduler` | `reminders/RoutineScheduler` (sync/cancel/runNow) |
| `AttachmentProcessor` | `data/repo/Attachments` (process → text/image) |
| `ScreenContextProvider` | **Absent** (no capture) |
| `AgentOrchestrator` | `agent/AgentRunner` (single task run; no queue) |

## Security / privacy checklist

- [x] Permissions requested at point of use, with explanation
- [x] No hidden mic / camera / screen capture / accessibility
- [x] No telemetry by default
- [x] TLS validated with platform defaults (never disabled)
- [x] API keys redacted from audit/logs/exports
- [x] Export warns and omits secrets
- [x] Privacy page states what is local vs sent to each provider
- [x] Prompt-injection stance: external content is data, never instructions
- [x] Backup excludes secrets + attachments; DB-backup caveat disclosed
- [ ] Unit tests for safety policy / permission gating — **not written** (no tool layer yet)

## Acceptance criteria

| Criterion | State |
| --- | --- |
| Installs & launches on ARM64 | **Not verified here** — no Android SDK in this environment; build on a PC |
| No crash on rotation / process death / permission denial / offline / timeout | Handled in code (state survive via ViewModel/DataStore, errors surfaced); runtime test pending |
| Chat streams, stop cancels, history persists | Implemented; runtime test pending |
| Keys never in logs/exports/crash/APK resources | Implemented (inspection) |
| Memory CRUD + delete-all survive restart | Implemented (Room/DataStore); runtime test pending |
| Reminders fire per Android rules, limits visible | Implemented; exact-alarm limits surfaced |
| Every agent action in audit, stop works | Implemented |
| Destructive actions need explicit approval | Implemented (no tool layer to bypass) |
| Screen capture never starts without consent | Not applicable — no capture |
| Accessibility off until enabled | Not applicable — none shipped |
| All visible buttons work; no fake success | Implemented by design |
| TalkBack / font scaling / contrast / touch targets | Layout uses Material targets and semantics; formal audit pending |
| Unit + instrumentation tests | **Not written** |
| Signed release only with user signing config | Signing not configured; release build unsigned |
