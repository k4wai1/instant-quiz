# Autonomous workflow

Instant Quiz is designed to be completed and maintained by coding agents with minimal human input.

## Roles

- **build** (primary agent): implements milestones, edits code and docs, runs the fast local audit, pushes a `ci-build` branch and reads GitHub Actions logs until green.
- **reviewer** (subagent): read-only auditor. Cannot write or edit. Runs shell commands, inspects files, checks the latest CI run and artifact, and returns `APPROVED` or `CHANGES_REQUESTED` with `file:line` citations.

The configuration lives in `opencode.json`; the rules live in `AGENTS.md`.

## Milestones

`ROADMAP.md` defines M0 through M5. The builder always picks the first unchecked milestone and does not advance until:

1. The milestone deliverables exist.
2. `docs/` is updated in the same change.
3. `./scripts/audit.sh` passes locally.
4. The GitHub Actions run on the pushed branch is green.
5. The APK artifact is downloaded into `./dist/`.
6. The reviewer returns `APPROVED`.

## Remote build loop

Local Gradle builds are forbidden. The `remote-github-build` skill in `.opencode/skills/remote-github-build/SKILL.md` drives the loop:

1. Commit and push the current branch.
2. `gh run watch --exit-status` on the latest run.
3. On failure, `gh run view --log-failed`, fix locally, amend and force-push.
4. On success, `gh run download -D ./dist`.
5. Normal builds produce workflow artifacts (3-day retention). Version tags (`v*`) publish a GitHub Release with both the debug and release APKs. Both variants are signed with the same keystore, stored only as repository secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`), so either variant can update the other and future releases keep the same signature.

## Audit

`scripts/audit.sh` is the fast, deterministic local gate. It checks:

- GPL-3.0 license and README files.
- Identity hygiene: only `k4wai1`, no real names.
- SPDX headers and zero comments in Kotlin sources.
- SDK lock (`compileSdk 34`, build tools `34.0.0`).
- Low-memory Gradle settings.
- Presence of the documentation set.

The real-name scan is optional so the repository never stores a personal name. Set `INSTANT_QUIZ_IDENTITY_PATTERN` to a local regular expression (for example, an untracked value in your shell) when running the audit. The home-path check always runs and rejects `/home/<user>` or `/Users/<user>` leaks.

## Human contribution

1. Read `SPEC.md`, `AGENTS.md` and `ROADMAP.md`.
2. Pick an unchecked milestone or open a focused issue.
3. Keep changes small and documented.
4. Run the audit, push a branch and let GitHub Actions build the APK.
5. Request a read-only review before merging.

## Hardware constraints

The local machine is only for editing and fast audits. Gradle, R8 and the Android toolchain run on GitHub-hosted runners. The local `gradle.properties` still keeps conservative values so an accidental local invocation does not exhaust RAM, but it is not the build path.
