# Instant Quiz

<p align="center">
  <img src="assets/logo.png" alt="Instant Quiz logo" width="160" />
</p>

<p align="center">
  <strong>Raise your hand in class without missing a beat.</strong>
</p>

<p align="center">
  <a href="README.es.md">Español</a> · English
</p>

Instant Quiz is an ultra-lightweight, open-source Android assistant for fast classroom participation. It keeps a rolling audio buffer in the background, transcribes the last **1, 5, 10 or 20 minutes** with **Groq Whisper**, and sends the transcript plus optional photos of your notes or the whiteboard to **DeepSeek V4.1** (or any OpenAI-compatible multimodal endpoint) to produce short, ready-to-say questions and contributions.

## Features

- **20-minute circular audio buffer:** a foreground service records 16 kHz mono PCM in rotating 60-second chunks and exports 64 kbps `.m4a` clips on demand.
- **One-tap intervention:** press `1m`, `5m`, `10m` or `20m` to transcribe that window and get three concise options: a natural doubt, a practical case and a connected contribution. A compact live waveform drives a small record button and a confirmed clear-recording action.
- **Visual context:** attach a photo from the system camera or the gallery; images are compressed and sent with the next message.
- **Persistent class chats:** compact chat list with auto-updated class titles and locale-aware dates (`Monday, 12/07/2026` in English, `Lunes, 07/12/2026` in Spanish).
- **Full control:** configure Groq and LLM keys, base URL, model, optional Groq HTTP proxy, `reasoning_effort`, edit or restore the system prompt, switch the interface language and choose the theme.
- **Dark Pastel Neon UI:** Catppuccin-inspired dark palette by default with an optional light theme, no heavy animations, R8-shrunk release build.
- **Private by design:** keys stay in DataStore, audio lives in the app cache and images stay in app-private storage. No analytics.

## Requirements

- Android 8.0 (API 26) or newer.
- A [Groq](https://console.groq.com) API key for transcription.
- An OpenAI-compatible multimodal API key and endpoint for the LLM (DeepSeek by default).

## Build

Builds run on GitHub Actions and are published as workflow artifacts. Push a branch or run the workflow manually, then download the APK. Version tags (`v*`) additionally publish a GitHub Release with a debug APK and a release APK, both signed with the same project key so they can update each other:

```bash
gh run list --limit 1
gh run watch <run-id> --exit-status
gh run download <run-id> -D ./dist
```

A local build is optional for maintainers and is intentionally avoided in this repository because it is slow on modest hardware:

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
chmod +x scripts/audit.sh
./scripts/audit.sh
./gradlew assembleDebug --no-daemon
```

Toolchain: Gradle 8.7, AGP 8.5.2, Kotlin 1.9.24, `compileSdk 34`, `minSdk 26`, Java 17 target.

## Usage

1. Open **Settings** and paste your Groq and LLM keys.
2. Pick or create a class chat.
3. Press the central **Record** button. The buffer timer starts.
4. When you want to intervene, tap a time pill. The app transcribes that window and asks the LLM for three short options.
5. Optionally attach a photo of the board or your notes before sending a manual question.
6. Tap **Copy** on an answer and say it in class.

## Project layout

```text
app/src/main/java/io/github/k4wai1/instantquiz/
  audio/       foreground capture service, ring buffer, AAC exporter
  data/        Room entities, DAO, database, DataStore settings
  di/          manual AppContainer
  network/     Groq transcription and multimodal LLM clients
  ui/          Compose theme, screens and view model
  util/        image compression and localized date formatting
docs/          architecture, audio pipeline, API and UI notes
scripts/       audit script
```

## Documentation

- [Architecture](docs/architecture.md)
- [Audio pipeline](docs/audio-pipeline.md)
- [API clients](docs/api-clients.md)
- [UI screens](docs/ui-screens.md)
- [Autonomous workflow](docs/autonomy.md)

## Contributing

Read [AGENTS.md](AGENTS.md) and [ROADMAP.md](ROADMAP.md). Work milestone by milestone, keep `docs/` in sync, run `./scripts/audit.sh`, and request a read-only review before marking a milestone complete.

## License

Instant Quiz is free software released under the **GNU General Public License v3.0 or later** (`GPL-3.0-or-later`). See [LICENSE](LICENSE).

## Author

Made by [k4wai1](https://github.com/k4wai1).
