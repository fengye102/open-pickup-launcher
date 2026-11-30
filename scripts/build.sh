#!/usr/bin/env bash
# Thin wrapper: the real driver is scripts/build.py (cross platform, no Gradle).
set -euo pipefail
exec python3 "$(cd "$(dirname "$0")/.." && pwd)/scripts/build.py" "$@"
