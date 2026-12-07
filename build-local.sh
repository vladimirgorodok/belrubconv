#!/usr/bin/env bash
# Сборка BelRubConv: ./build-local.sh [assembleDebug|assembleRelease|testDebugUnitTest]
set -euo pipefail
cd "$(dirname "$0")"

export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
export ANDROID_HOME="${ANDROID_HOME:-$ANDROID_SDK_ROOT}"

TASK="${1:-assembleRelease}"
shift || true

exec ./gradlew ":app:${TASK}" "$@"
