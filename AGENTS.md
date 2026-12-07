# AGENTS.md — Instant Quiz Governance

## 1. Identity, licensing and privacy (critical)

- Use ONLY the GitHub handle `k4wai1` (`https://github.com/k4wai1/instant-quiz`) in code headers, UI credits, documentation and commit messages.
- NEVER include a real personal name, private email or a local home path containing a username.
- License: GNU General Public License v3.0 or later (`GPL-3.0-or-later`).
- Every `.kt` file MUST start on line 1 with `// SPDX-License-Identifier: GPL-3.0-or-later`.
- The root `LICENSE` file MUST contain the full official GPL-3.0 text.

## 2. Zero comments and parallel documentation

- Source files (`.kt`, `.kts`, `.xml`) MUST NOT contain comments. The only exception is line 1 of `.kt` files with the SPDX header.
- Every functional change in `app/src/main/` MUST update the matching document in `docs/` in the same change:
  - `docs/architecture.md`
  - `docs/audio-pipeline.md`
  - `docs/api-clients.md`
  - `docs/ui-screens.md`
  - `docs/autonomy.md`

## 3. Local SDK and remote-only builds

- Never compile on this machine. Local Gradle, `./gradlew`, `gradle`, Android toolchains and NDK builds are forbidden because they are slow and resource-heavy here.
- All compilation MUST run in GitHub Actions through the `remote-github-build` skill and `.github/workflows/ci-build.yml`.
- Use `gh run watch --exit-status` to wait for the remote build; on failure read `gh run view --log-failed`, fix locally, amend the build commit and push again.
- Download successful APKs with `gh run download` into `./dist/`. Normal builds are workflow artifacts, not GitHub Releases. Releases are only created from version tags when explicitly requested.
- Use the SDK already installed on the machine only for reference. Do not run `sdkmanager`. The pinned configuration is `compileSdk = 34`, `buildToolsVersion = "34.0.0"`, `minSdk = 26`, `targetSdk = 34`.
- `gradle.properties` MUST keep:
  - `org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m -XX:+UseSerialGC -Dfile.encoding=UTF-8`
  - `kotlin.daemon.jvmargs=-Xmx1024m -XX:+UseSerialGC`
  - `org.gradle.workers.max=2`
  - `org.gradle.parallel=false`
  - `org.gradle.caching=false`
- Do not add Hilt/Dagger, Retrofit, Moshi, Lottie, CameraX or Compose animation libraries. Keep dependencies minimal.

## 4. Autonomous milestone protocol

1. Read `SPEC.md` and `ROADMAP.md`; find the first unchecked milestone.
2. Implement every deliverable for that milestone and update `docs/` in the same change.
3. Run `./scripts/audit.sh` locally, then trigger the remote build through the skill: push `ci-build`, wait for a green `gh run watch`, and download the APK into `./dist/`. Never run a local Gradle build.
4. Delegate review to the `reviewer` subagent (read-only) against `SPEC.md` and this file.
5. If the reviewer returns `CHANGES_REQUESTED`, fix every finding and repeat steps 3 and 4.
6. Only after `APPROVED` and a green CI run, mark the milestone `[x]` in `ROADMAP.md`.
7. Continue with the next milestone until all are checked.

## 5. Review contract

The reviewer must verify:

- GPL-3.0 licensing and SPDX headers.
- Only `k4wai1` is credited; no real identity leaks.
- Zero comments in source files.
- SDK lock and low-memory Gradle settings.
- `docs/` matches the implementation.
- `./scripts/audit.sh` passes.
- The latest GitHub Actions run is green and the APK artifact was downloaded to `./dist/`; the reviewer must reject any local Gradle build used as proof.
- Debug and release APKs are signed with the same project keystore supplied through GitHub Actions secrets, so either variant can update the other.
- No secrets, API keys, keystores or personal data committed.

Output exactly `APPROVED` or `CHANGES_REQUESTED` with `file:line` citations.

## 6. Security

- Never commit API keys or tokens.
- Never log request bodies that may contain user audio, images or keys.
- Keep all network traffic on HTTPS endpoints configured by the user.
