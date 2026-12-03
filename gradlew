#!/usr/bin/env sh
# Small wrapper bootstrap. It uses Gradle from PATH when available, otherwise
# downloads the pinned Gradle distribution into GRADLE_USER_HOME.
set -eu
VERSION="8.13"
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
INSTALL_DIR="$GRADLE_USER_HOME/wrapper/dists/gradle-$VERSION-bin/losyash"
GRADLE_BIN="$INSTALL_DIR/gradle-$VERSION/bin/gradle"
if [ ! -x "$GRADLE_BIN" ]; then
  mkdir -p "$INSTALL_DIR"
  ARCHIVE="$INSTALL_DIR/gradle-$VERSION-bin.zip"
  URL="https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fL "$URL" -o "$ARCHIVE"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$ARCHIVE" "$URL"
  else
    echo "Install Gradle $VERSION or install curl/wget to download it." >&2
    exit 1
  fi
  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$ARCHIVE" -d "$INSTALL_DIR"
  else
    echo "The unzip command is required to unpack Gradle." >&2
    exit 1
  fi
fi
exec "$GRADLE_BIN" "$@"
