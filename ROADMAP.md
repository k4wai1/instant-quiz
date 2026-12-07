# ROADMAP.md — Instant Quiz autonomous execution plan

- [x] **M0 — Environment, licensing and Gradle skeleton**
  - Detect the installed Android SDK without downloading packages.
  - Create `LICENSE` (GPL-3.0), `README.md`, `README.es.md`, `scripts/audit.sh`, `AGENTS.md`, `opencode.json`, `SPEC.md` and `docs/`.
  - Create the Gradle Kotlin DSL skeleton, low-memory `gradle.properties`, R8 config and manifest permissions.
  - Add `.github/workflows/ci-build.yml` and verify the SDK lock through a green GitHub Actions run with a downloaded APK artifact.

- [x] **M1 — Persistence and localization**
  - Implement Room entities, DAO and database.
  - Implement the DataStore settings repository.
  - Implement localized day/date formatting for Spanish and English.
  - Document the schema in `docs/architecture.md`.

- [x] **M2 — Circular audio buffer and AAC export**
  - Implement the foreground capture service with rotating 60-second PCM chunks.
  - Keep a 20-minute window and prune old chunks.
  - Export 1, 5, 10 and 20 minute windows as 64 kbps AAC `.m4a`.
  - Document the pipeline in `docs/audio-pipeline.md`.

- [x] **M3 — Groq and multimodal LLM clients**
  - Implement the Groq multipart transcription client.
  - Implement the OpenAI-compatible multimodal chat client with image data URLs and `reasoning_effort`.
  - Parse and strip `[CLASS_TITLE: ...]`.
  - Document payloads in `docs/api-clients.md`.

- [x] **M4 — Dark Pastel Neon UI**
  - Implement the theme, main session screen, chat drawer, settings and credits.
  - Implement camera, gallery and text context input.
  - Document navigation and state in `docs/ui-screens.md`.

- [x] **M5 — Integration, release verification and final audit**
  - Wire `AppContainer`, view model, service and repositories end to end.
  - Run `./scripts/audit.sh`, push to `ci-build` and wait for a green GitHub Actions run.
  - Confirm the debug APK artifact is downloaded to `./dist/`, the release size stays lightweight, and receive reviewer approval.
