#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAIN_BUILD_DIR="$ROOT_DIR/build/local-verify/main"
TEST_BUILD_DIR="$ROOT_DIR/build/local-verify/local-test"

rm -rf "$ROOT_DIR/build/local-verify"
mkdir -p "$MAIN_BUILD_DIR" "$TEST_BUILD_DIR"

find "$ROOT_DIR/src/main/java" -name "*.java" -print0 \
  | xargs -0 javac -d "$MAIN_BUILD_DIR"

find "$ROOT_DIR/src/local-test/java" -name "*LocalTest.java" -print0 \
  | xargs -0 javac -cp "$MAIN_BUILD_DIR" -d "$TEST_BUILD_DIR"

java -cp "$MAIN_BUILD_DIR:$TEST_BUILD_DIR" com.cachemesh.storage.InMemoryCacheStoreLocalTest

echo "Local source verification passed."
