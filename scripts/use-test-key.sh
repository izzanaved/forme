#!/usr/bin/env bash
# For CI: puts the key from TEST_KEYSTORE where the Android build looks for its debug key.
set -euo pipefail
if [ -z "${TEST_KEYSTORE:-}" ]; then
  echo "::warning title=Throwaway key::TEST_KEYSTORE is not set, so this build can't update another one on a phone."
  exit 0
fi
umask 077
dir="${ANDROID_USER_HOME:-$HOME/.android}"
mkdir -p "$dir"
printf %s "$TEST_KEYSTORE" | tr -d '[:space:]' | base64 --decode > "$dir/debug.keystore" || { echo "::error::TEST_KEYSTORE is not complete."; exit 1; }
keytool -list -keystore "$dir/debug.keystore" -storepass android -alias androiddebugkey > /dev/null || { echo "::error::TEST_KEYSTORE is not a usable key."; exit 1; }
echo "Using the lasting test key."
