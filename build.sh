#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
mkdir -p "$ROOT/out"
javac -encoding UTF-8 -d "$ROOT/out" $(find "$ROOT/src" -name "*.java")
echo "编译完成：out/"
