#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAIN_BUILD_DIR="$ROOT_DIR/build/local-benchmark/main"
BENCHMARK_BUILD_DIR="$ROOT_DIR/build/local-benchmark/benchmark"

rm -rf "$ROOT_DIR/build/local-benchmark"
mkdir -p "$MAIN_BUILD_DIR" "$BENCHMARK_BUILD_DIR"

find "$ROOT_DIR/src/main/java" -name "*.java" -print0 \
  | xargs -0 javac -d "$MAIN_BUILD_DIR"

javac -cp "$MAIN_BUILD_DIR" \
  -d "$BENCHMARK_BUILD_DIR" \
  "$ROOT_DIR/src/local-test/java/com/cachemesh/storage/InMemoryCacheStoreBenchmark.java"

java -cp "$MAIN_BUILD_DIR:$BENCHMARK_BUILD_DIR" com.cachemesh.storage.InMemoryCacheStoreBenchmark
