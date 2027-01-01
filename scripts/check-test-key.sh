#!/usr/bin/env bash
# Fails when a test build is not signed with the lasting key, because it could not update the one on the phone.
# Usage: check-test-key.sh APK
set -euo pipefail
expected=bf1366496384568efe81c25a0fd9f86e939493b3744c045d4eefe22f3d1ca344 # Public. Changes only if the key is replaced.
signer="$(ls -d "$ANDROID_HOME"/build-tools/* | tail -1)/apksigner"
actual="$("$signer" verify --print-certs "$1" | sed -n 's/.*certificate SHA-256 digest: //p')"
if [ "$actual" != "$expected" ]; then
  echo "::error title=Wrong test key::Signed with ${actual:-no key}, expected $expected. Check the secret TEST_KEYSTORE."
  exit 1
fi
echo "Signed with the lasting test key, $actual"
