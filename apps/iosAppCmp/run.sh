#!/usr/bin/env bash
# Builds, installs and launches the CMP-on-iOS app (RIM CMP) on an iOS simulator.
# Used by the "iosAppCmp" Android Studio run configuration (.run/iosAppCmp.run.xml)
# and can be run standalone from a terminal.
#
# Usage: ./iosAppCmp/run.sh [simulator-name]
set -euo pipefail

SIMULATOR_NAME="${1:-iPhone 17}"
BUNDLE_ID="com.rim.cmp"
SCHEME="RimCmp"
# Keep xcodebuild's DerivedData out of Tuist's own "Derived/" folder to avoid clashes.
DERIVED_DATA="./.xcode-derived"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Ensure a JDK is on PATH for the embedded Gradle framework build.
if [ -z "${JAVA_HOME:-}" ] && [ -f "$HOME/.sdkman/candidates/java/current/bin/java" ]; then
    export JAVA_HOME="$HOME/.sdkman/candidates/java/current"
fi

echo "==> Generating Xcode project (tuist)"
tuist generate --no-open

echo "==> Booting simulator: $SIMULATOR_NAME"
xcrun simctl boot "$SIMULATOR_NAME" 2>/dev/null || true
open -a Simulator || true

echo "==> Building $SCHEME"
xcodebuild \
    -workspace iosAppCmp.xcworkspace \
    -scheme "$SCHEME" \
    -configuration Debug \
    -destination "platform=iOS Simulator,name=$SIMULATOR_NAME" \
    -derivedDataPath "$DERIVED_DATA" \
    build

APP_PATH="$DERIVED_DATA/Build/Products/Debug-iphonesimulator/${SCHEME}.app"

echo "==> Installing and launching $BUNDLE_ID"
xcrun simctl install "$SIMULATOR_NAME" "$APP_PATH"
xcrun simctl launch "$SIMULATOR_NAME" "$BUNDLE_ID"
