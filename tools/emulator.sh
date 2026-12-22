#!/usr/bin/env bash
set -euo pipefail

readonly AVD=pixel

if [[ ! -f "${ANDROID_AVD_HOME}/${AVD}.ini" ]]; then
  avdmanager create avd --name "${AVD}" --device pixel_6 \
    --package "system-images;android-36;google_apis;x86_64" < /dev/null
fi

rm -rf "${ANDROID_AVD_HOME}/${AVD}.avd/"*.lock

exec emulator -avd "${AVD}" -gpu swiftshader_indirect -no-audio -no-boot-anim -no-snapshot -no-metrics
