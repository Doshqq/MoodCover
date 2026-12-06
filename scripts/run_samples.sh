#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

./gradlew installDist -q

BIN="build/install/mood-cover/bin/mood-cover"
OUT="sample"
mkdir -p "$OUT"

for config in config/*.wrapped.json; do
    name="$(basename "$config" .wrapped.json)"
    echo "== $name =="
    "$BIN" wrapped --config "$config" --output "$OUT/$name.png"
done
