#!/usr/bin/env bash
# Se ejecuta dentro del contenedor de compilación (ver `make sign`).
set -euo pipefail

readonly OUTPUT="${1:?Falta el nombre del APK firmado}"
readonly UNSIGNED=app/build/outputs/apk/release/app-release-unsigned.apk
readonly APKSIGNER="${ANDROID_HOME}/build-tools/36.0.0/apksigner"

# Certificado del APK publicado en Google Play. Con otro, Android rechaza la actualización.
readonly EXPECTED_CERT=9c8d6832c7f1777e420fd4880fff4f6e9b6854c40e11799456591573a4bbf5fa

"${APKSIGNER}" sign --ks /keystore.jks --ks-key-alias key0 --ks-pass env:APP_SIGNING_PASSWORD \
  --v4-signing-enabled false --out "${OUTPUT}" "${UNSIGNED}"

if ! "${APKSIGNER}" verify --print-certs "${OUTPUT}" | grep -qF "SHA-256 digest: ${EXPECTED_CERT}"; then
  rm -f "${OUTPUT}"
  echo "El APK no quedó firmado con la clave original" >&2
  exit 1
fi
