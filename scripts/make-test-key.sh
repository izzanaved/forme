#!/usr/bin/env bash
# Makes the lasting key for test builds and prints it as one line of text. Run it once, on a machine you trust.
# Save the line as the repository secret TEST_KEYSTORE and in a password manager. Never commit or share it.
# The names and the password are the ones Android expects of every debug key. Only the key itself is secret.
set -euo pipefail
umask 077
dir="$(mktemp -d)"
trap 'rm -rf "$dir"' EXIT
cd "$dir"
MSYS_NO_PATHCONV=1 openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 10950 -subj "/CN=Forme test builds" -keyout key.pem -out cert.pem 2> log.txt || { cat log.txt >&2; exit 1; }
openssl pkcs12 -export -name androiddebugkey -inkey key.pem -in cert.pem -out test.p12 -passout pass:android
openssl base64 -A -in test.p12
echo
echo "Copy the whole line above. Its fingerprint, which is not secret: $(openssl x509 -in cert.pem -outform DER | openssl dgst -sha256 | sed 's/.*= *//')" >&2
