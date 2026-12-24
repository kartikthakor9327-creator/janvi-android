#!/usr/bin/env sh
set -e
APP_HOME=$(cd "$(dirname "$0")" && pwd)
GRADLE_VER="8.7"
DIST_ZIP="$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VER}-bin.zip"
DIST_DIR="$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VER}-bin/gradle-${GRADLE_VER}"
if [ ! -x "$DIST_DIR/bin/gradle" ]; then
  mkdir -p "$(dirname "$DIST_ZIP")" "$DIST_DIR"
  curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VER}-bin.zip" -o "$DIST_ZIP"
  unzip -qo "$DIST_ZIP" -d "$(dirname "$DIST_DIR")"
  chmod +x "$DIST_DIR/bin/gradle"
fi
exec "$DIST_DIR/bin/gradle" -p "$APP_HOME" "$@"
