# Architecture

## Module map

| Package | Responsibility |
| --- | --- |
| `audio` | foreground capture service, ring buffer, AAC window exporter |
| `data` | Room entities, DAO, database, DataStore settings and defaults |
| `di` | manual `AppContainer` |
| `network` | Groq transcription and multimodal chat clients |
| `ui` | Compose theme, root navigation, screens and `MainViewModel` |
| `util` | image compression, localized dates |

## Composition root

`InstantQuizApp` creates a single `AppContainer` on startup. The container owns:

- `AppDatabase` and `ChatDao`
- `SettingsRepository`
- `AudioController`
- `GroqTranscriptionClient`
- `DeepSeekChatClient`

`MainViewModel.Factory` receives the application, reads the container and exposes one `StateFlow<UiState>` built with `combine`.

## State model

`UiState` contains sessions, the current session, messages, settings, recording state, buffer duration, the current audio level, a busy flag, an optional error status and the pending images. Messages are observed with `flatMapLatest` on the selected chat id.

## Persistence

Room database `instant_quiz.db`, version 2.

- `chat_sessions(id, title, isTitleLocked, createdAt, updatedAt)`
- `chat_messages(id, sessionId, role, content, audioWindowMinutes, imagePath, imagePaths, timestamp)`

`imagePaths` stores a JSON array of local image paths. `imagePath` remains for messages created before schema 2 and is read as a fallback. `chat_messages.sessionId` cascades on delete. The session list is sorted by `updatedAt`.

Settings use a Preferences DataStore named `instant_quiz_settings` with keys for the Groq key/model/base URL, the optional Groq proxy host/port/user/password, LLM base URL/key/model, reasoning effort, system prompt, language and theme. The theme key defaults to `dark`; `light` selects the secondary palette.

## Threading

- Room and DataStore use their own dispatchers.
- Network calls and audio export run on `Dispatchers.IO`.
- Compose collects state with `collectAsState` from the Compose runtime.
- The capture service records on an IO coroutine scope and publishes `AudioRingBuffer.isRecording`, `bufferMs` and `level`.

## Language and dates

The interface uses Android string resources (`values` and `values-es`). The language setting applies through `AppCompatDelegate.setApplicationLocales`; `system` clears the override.

`DateFormatter` selects the pattern from the resolved locale:

- Spanish: `EEEE, dd/MM/yyyy`
- English: `EEEE, MM/dd/yyyy`

The first letter is capitalized.
