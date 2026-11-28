#!/usr/bin/env bash
# Сборка BelRubConv
set -euo pipefail
cd "$(dirname "$0")"
export ANDROID_SDK_ROOT=/opt/android-sdk
./gradlew assembleRelease \
  -Pandroid.aapt2FromMavenOverride=/root/workspace/_tools/bin/aapt2-override/aapt2 \
  "$@"