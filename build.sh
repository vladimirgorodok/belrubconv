#!/bin/bash
# Build script for BelRubConv APK
# Usage: ./build.sh [debug|release|install|publish]

set -e

BUILD_TYPE="${1:-debug}"
APP_NAME="BelRubConv"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "========================================"
echo "  Building $APP_NAME ($BUILD_TYPE)"
echo "========================================"

# Set up environment
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
if [ -d "$ANDROID_SDK_ROOT" ]; then
  export PATH="$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin"
fi

# Build
cd "$SCRIPT_DIR"
chmod +x gradlew

case "$BUILD_TYPE" in
  debug|release)
    if [ "$BUILD_TYPE" = "release" ]; then
      ./gradlew assembleRelease
    else
      ./gradlew assembleDebug
    fi
    ;;
  install)
    ./gradlew assembleDebug install
    ;;
  publish)
    ./gradlew assembleRelease
    # Create release tag
    VERSION=$(grep 'versionName' app/build.gradle | grep -oP '"[^"]*"' | head -1 | tr -d '"')
    git tag "v${VERSION:-1.0}" -m "Release v${VERSION:-1.0}"
    echo "Release v${VERSION:-1.0} ready. Push with: git push origin v${VERSION:-1.0}"
    ;;
  *)
    echo "Usage: $0 [debug|release|install|publish]"
    exit 1
    ;;
esac

echo "========================================"
echo "  Build complete! APK at:"
find app/build -name "*.apk" -type f 2>/dev/null | head -1
echo "========================================"