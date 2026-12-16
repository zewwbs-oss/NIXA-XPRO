#!/usr/bin/env bash
set -euo pipefail
# Run inside Ubuntu proot-distro, from extracted NIXA_XPRO folder.
apt update
apt install -y openjdk-17-jdk wget unzip
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"
if ! command -v sdkmanager >/dev/null 2>&1; then
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  cd /tmp
  wget -O cmdline-tools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q -o cmdline-tools.zip
  mkdir -p "$ANDROID_HOME/cmdline-tools/latest"
  cp -r cmdline-tools/* "$ANDROID_HOME/cmdline-tools/latest/"
fi
yes | sdkmanager --licenses >/dev/null || true
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
if ! command -v gradle >/dev/null 2>&1; then
  cd /tmp
  wget -O gradle.zip https://services.gradle.org/distributions/gradle-8.9-bin.zip
  unzip -q -o gradle.zip
  export PATH="/tmp/gradle-8.9/bin:$PATH"
fi
cd "$(dirname "$0")"
gradle --no-daemon assembleDebug
APK="app/build/outputs/apk/debug/app-debug.apk"
test -f "$APK"
echo "BUILD BERHASIL: $APK"
if [ -d /sdcard/Download ]; then
  cp "$APK" /sdcard/Download/NIXA_XPRO.apk
  echo "APK disalin ke /sdcard/Download/NIXA_XPRO.apk"
fi
