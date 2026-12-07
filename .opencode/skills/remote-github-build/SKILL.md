---
name: remote-github-build
description: Delegate all heavy Android/Gradle builds to GitHub Actions with the gh CLI, read remote failure logs, fix locally, and download the APK artifact. Use whenever a build, assemble, release or compile is needed for this project.
---

# Remote GitHub build protocol

## Strict rules

1. NEVER run `./gradlew`, `gradle`, `cargo build`, `make`, `cmake`, Android/NDK toolchains or any heavy compiler on this machine.
2. Local verification is limited to fast, non-compiling checks: `./scripts/audit.sh`, file inspection, syntax reading and static review.
3. All compilation happens in GitHub Actions. A green CI run plus a downloaded artifact is the only accepted build proof.
4. Do not create a GitHub Release for normal builds. Builds produce workflow artifacts; releases are only created from version tags when explicitly requested.
5. Keep `local.properties` untracked. CI uses the runner's Android SDK.

## Protocol

### Step 1: Check the workflow and push a build branch

Require `.github/workflows/ci-build.yml`. For iterative fixes, work on `ci-build` (or the current non-main branch) and amend the same commit to keep history clean.

```bash
git add -A
git commit -m "ci: build check"
git push -u origin HEAD
```

For subsequent fixes on the same branch:

```bash
git add -A
git commit --amend --no-edit
git push -f origin HEAD
```

### Step 2: Watch the latest run

```bash
sleep 3
RUN_ID=$(gh run list --branch "$(git branch --show-current)" --limit 1 --json databaseId --jq '.[0].databaseId')
gh run watch "$RUN_ID" --exit-status
```

### Step 3: Fix remote failures

```bash
gh run view "$RUN_ID" --log-failed | tail -n 160
```

Read the exact compiler or dependency error, fix the files locally, amend, force-push and repeat Step 2 until `gh run watch` exits with code 0. Never fall back to a local Gradle build.

### Step 4: Download the artifact

```bash
rm -rf ./dist && mkdir -p ./dist
gh run download "$RUN_ID" -D ./dist
ls -lh ./dist
```

Report the exact artifact path inside `./dist`.

### Step 5: Merge or continue

Only after a green run, move the verified commit to `main` and push. Tagging (`v1.0.0`) is a separate, explicit release decision.

## Failure policy

- If `gh` is unauthenticated, stop and report it instead of compiling locally.
- If no remote exists, create the GitHub repository only after confirming the target owner and name.
- If the workflow does not start, inspect `gh run list` and the repository Actions settings.
