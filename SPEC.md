# SPEC.md — Instant Quiz

## 1. Overview and license

- **App name:** Instant Quiz
- **Purpose:** Ultra-lightweight Android assistant for fast classroom participation. It keeps a rolling audio buffer in the background, transcribes the last 1, 5, 10 or 20 minutes with Groq Whisper, and sends the transcript plus optional photos of notes or the whiteboard to a multimodal OpenAI-compatible LLM (DeepSeek V4.1 by default) to produce short, ready-to-say questions and contributions.
- **License:** GNU General Public License v3.0 (`GPL-3.0-or-later`). The repository root contains the full `LICENSE` text and every Kotlin source file starts with the SPDX header.
- **Author:** GitHub handle [`k4wai1`](https://github.com/k4wai1). No real personal name, private email or local username is published anywhere in the repository.

## 2. Architecture principles

- **Zero bloat:** manual dependency container (`AppContainer`), no Hilt/Dagger, no Retrofit, no Moshi, no Lottie, no decorative animation libraries.
- **Stack:**
  - Kotlin 1.9.24 + Coroutines.
  - Jetpack Compose + Material 3, dark theme by default with an optional light palette.
  - OkHttp 4 + `org.json` for REST calls.
  - Room (SQLite) for chats and messages.
  - DataStore Preferences for settings.
  - System camera intent and the photo picker for image context.
- **Build:** AGP 8.5.2, Gradle 8.7, Java 17 target, `compileSdk = 34`, `minSdk = 26`, `targetSdk = 34`. R8 full mode for release builds.
- **Low-memory build:** Gradle runs with a 1536 MB heap, serial GC and two workers.

## 3. Visual design (Dark Pastel Neon)

- **Background:** `#0D0E14`
- **Surface:** `#161822`
- **Elevated surface:** `#1D2030`
- **Outline:** `#262938`
- **Primary / record:** Lavender `#CBA6F7`
- **Secondary / time pills:** Sky `#89DCEB`
- **Active / send:** Mint `#A6E3A1`
- **Alert / stop:** Rose `#F38BA8`
- **Primary text:** `#CDD6F4`
- **Secondary text:** `#9399B2`

The dark palette is the default. Settings offers an optional light palette as the secondary theme: background `#F3F3FA`, surface `#FFFFFF`, elevated surface `#E8E8F2`, outline `#D3D3E2`, deeper accent variants and primary text `#1E1E2A`.

## 4. Screens

### 4.1 Main session

- Compact top bar: chat drawer button, current class title, Settings, Credits.
- Message feed: transcriptions, text messages, image thumbnails and assistant answers with a Copy action.
- Compact live waveform with a small record/stop button and a live buffer timer.
- Clear-recording action that stops capture if needed and discards the buffered audio after confirmation.
- Time pills `1m`, `5m`, `10m`, `20m` that export the selected window, transcribe it and ask the LLM.
- Input bar with a three-way context menu: system camera, gallery and text. Images are attached to the next message.
- Processing indicator while transcription or the LLM request is running.

### 4.2 Chat drawer

- Two-line rows: class title (auto-updated by the LLM unless the user renamed it) and a localized day/date.
- Date formats: Spanish `EEEE, dd/MM/yyyy`; English `EEEE, MM/dd/yyyy`.
- Create, rename and delete chats.

### 4.3 Settings

- Groq API key and model.
- LLM base URL, API key and model.
- `reasoning_effort`: `none`, `low`, `medium`, `high`.
- Editable system prompt with a Restore default action.
- Language: System, Español, English.
- Theme: Dark (default) or Light.

### 4.4 Credits

- App name and version.
- Developer `k4wai1`.
- GPL-3.0 notice and source link.

## 5. Audio pipeline

- `AudioRecord` at 16 kHz, mono, 16-bit PCM inside a foreground service with `foregroundServiceType="microphone"`.
- Rotating 60-second chunks named `chunk_<startEpochMs>.pcm` under `cacheDir/audio_ring/`.
- Only the last 20 minutes are kept. Older chunks are pruned automatically.
- Export concatenates the requested window and encodes it with `MediaCodec` + `MediaMuxer` to AAC-LC, 64 kbps, 16 kHz mono `.m4a`.
- Approximate sizes: 1 min ~0.48 MB, 5 min ~2.4 MB, 10 min ~4.8 MB, 20 min ~9.6 MB. All stay under the Groq 25 MB per-file limit.

## 6. Network contracts

### 6.1 Groq transcription

- `POST https://api.groq.com/openai/v1/audio/transcriptions`
- `Authorization: Bearer <GROQ_KEY>`
- Multipart fields: `model`, `response_format=json`, `file`.
- Default model: `whisper-large-v3-turbo`.
- The response field `text` is used as the transcript.

### 6.2 LLM chat

- `POST <baseUrl>/chat/completions`
- OpenAI-compatible body: `model`, `messages`, `stream=false`, optional `reasoning_effort`.
- User messages may contain an array of `text` and `image_url` parts; images are JPEG data URLs resized to 1280 px on the longest side and compressed at 80%.
- The reply may end with `[CLASS_TITLE: short title]`; the app strips it and updates the chat title when the user has not locked it.

## 7. Persistence

### `chat_sessions`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `title` | TEXT | class title |
| `isTitleLocked` | INTEGER | manual rename flag |
| `createdAt` | INTEGER | epoch millis |
| `updatedAt` | INTEGER | epoch millis, drives localized date |

### `chat_messages`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT PK | UUID |
| `sessionId` | TEXT FK | cascade delete |
| `role` | TEXT | `user` or `assistant` |
| `content` | TEXT | text or transcript |
| `audioWindowMinutes` | INTEGER NULL | 1, 5, 10 or 20 |
| `imagePath` | TEXT NULL | local image path |
| `timestamp` | INTEGER | epoch millis |

Settings are stored with DataStore: Groq key/model/base URL, optional Groq HTTP proxy host/port/user/password, LLM base URL/key/model, reasoning effort, system prompt, language and theme.

## 8. Default system prompt

```text
Eres un copiloto académico ultrarrápido diseñado para ayudar a un estudiante universitario a participar activamente en clase en tiempo real.

Recibirás transcripciones recientes de lo que explica el profesor y, opcionalmente, fotos de apuntes, diapositivas o la pizarra.

Responde SIEMPRE en el idioma en que esté la clase, de forma directa, natural y sin saludos ni relleno. Genera exactamente 3 opciones breves (máximo 2 líneas cada una) listas para decir en voz alta:
1. [DUDA NATURAL]: Una pregunta sencilla y genuina sobre un detalle que acaba de explicar el profesor para pedir aclaración.
2. [CASO PRÁCTICO]: Una pregunta aplicando el concepto a un ejemplo concreto o excepción.
3. [APORTE]: Una conexión breve entre lo que dice el profesor y el contexto de los apuntes/clase.

Al final de tu respuesta, incluye en una última línea el título actualizado de la clase en máximo 5 palabras con el formato exacto:
[CLASS_TITLE: Nombre corto del tema]
```

## 9. Privacy

- API keys stay on the device in DataStore.
- Audio is written only to the app cache and deleted after transcription or when it leaves the 20-minute window.
- Images are copied into app-private storage and sent only to the configured LLM endpoint.
- No analytics, telemetry or third-party SDKs.
