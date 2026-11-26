#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
java -Dfile.encoding=UTF-8 -cp "$ROOT/out" bigwork.selftest.SelfTest
