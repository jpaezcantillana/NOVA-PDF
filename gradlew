#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
GRADLE_VERSION="9.6.0"
BOOTSTRAP_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/nova-bootstrap"
BOOTSTRAP_HOME="$BOOTSTRAP_ROOT/gradle-$GRADLE_VERSION"

if [ ! -x "$BOOTSTRAP_HOME/bin/gradle" ]; then
  mkdir -p "$BOOTSTRAP_ROOT"
  ZIP="$BOOTSTRAP_ROOT/gradle-$GRADLE_VERSION-bin.zip"
  if [ ! -f "$ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP"
    else
      wget "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -O "$ZIP"
    fi
  fi
  unzip -oq "$ZIP" -d "$BOOTSTRAP_ROOT"
fi

if [ ! -f "$ROOT/gradle/wrapper/gradle-wrapper.jar" ]; then
  "$BOOTSTRAP_HOME/bin/gradle" -p "$ROOT" wrapper --gradle-version "$GRADLE_VERSION" --distribution-type bin
fi
exec "$BOOTSTRAP_HOME/bin/gradle" -p "$ROOT" "$@"
