#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

echo "[1/7] License and README files"
test -f LICENSE
test -f README.md
test -f README.es.md
grep -q "GNU GENERAL PUBLIC LICENSE" LICENSE
grep -q "GPL-3.0" README.md
grep -q "GPL-3.0" README.es.md

echo "[2/7] Identity hygiene"
if [[ -n "${INSTANT_QUIZ_IDENTITY_PATTERN:-}" ]]; then
  if grep -rnEi --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude=local.properties --exclude=LICENSE "$INSTANT_QUIZ_IDENTITY_PATTERN" . 2>/dev/null; then
    echo "ERROR: real personal name detected"
    exit 1
  fi
else
  echo "note: INSTANT_QUIZ_IDENTITY_PATTERN not set, real-name scan skipped"
fi
if grep -rnE --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude=local.properties --exclude=LICENSE '(^|[[:space:]"/])/(home|Users)/[A-Za-z0-9._-]+' . 2>/dev/null; then
  echo "ERROR: local home path leaked"
  exit 1
fi

echo "[3/7] Zero comments and SPDX headers"
while IFS= read -r -d '' file; do
  first_line=$(head -n 1 "$file")
  if [[ "$first_line" != "// SPDX-License-Identifier: GPL-3.0-or-later" ]]; then
    echo "ERROR: missing SPDX header on line 1 of $file"
    exit 1
  fi
  if tail -n +2 "$file" | grep -nE '(^[[:space:]]*//|/\*|^[[:space:]]*\*)' >/dev/null; then
    echo "ERROR: forbidden comment in $file"
    tail -n +2 "$file" | grep -nE '(^[[:space:]]*//|/\*|^[[:space:]]*\*)'
    exit 1
  fi
done < <(find app/src -name "*.kt" -print0)

while IFS= read -r -d '' file; do
  if grep -nE '(^[[:space:]]*//|/\*|^[[:space:]]*\*)' "$file" >/dev/null; then
    echo "ERROR: forbidden comment in $file"
    exit 1
  fi
done < <(find . -maxdepth 2 -name "*.kts" -not -path "./build/*" -print0)

while IFS= read -r -d '' file; do
  if grep -n '<!--' "$file" >/dev/null; then
    echo "ERROR: forbidden XML comment in $file"
    exit 1
  fi
done < <(find app/src -name "*.xml" -print0)

echo "[4/7] Local SDK lock"
grep -q 'compileSdk = 34' app/build.gradle.kts
grep -q 'buildToolsVersion = "34.0.0"' app/build.gradle.kts
grep -q 'minSdk = 26' app/build.gradle.kts

echo "[5/7] Low-memory Gradle settings"
grep -q 'org.gradle.jvmargs=-Xmx1536m' gradle.properties
grep -q 'org.gradle.workers.max=2' gradle.properties
grep -q 'org.gradle.parallel=false' gradle.properties
grep -q 'org.gradle.caching=false' gradle.properties

echo "[6/7] Parallel documentation"
test -f docs/architecture.md
test -f docs/audio-pipeline.md
test -f docs/api-clients.md
test -f docs/ui-screens.md
test -f docs/autonomy.md
test -f AGENTS.md
test -f SPEC.md
test -f ROADMAP.md
python3 -m json.tool opencode.json >/dev/null

echo "[7/7] Secrets scan"
if grep -rnE --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude-dir=scripts --exclude=local.properties --exclude=LICENSE "(gsk_[A-Za-z0-9]{20,}|sk-[A-Za-z0-9]{20,})" . 2>/dev/null; then
  echo "ERROR: possible API key committed"
  exit 1
fi

echo "AUDIT PASSED."
