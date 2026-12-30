#!/usr/bin/env bash
# Makes the working copy of this skill (a skill folder can be read-only, and the engine writes gigabytes next to itself).
#   bash unpack.sh [folder]     default: ~/mc-explainer
set -euo pipefail
src="$(cd "$(dirname "$0")/.." && pwd)"
dest="${1:-$HOME/mc-explainer}"
if [ -f "$dest/engine/tools/scene.py" ]; then echo "working copy: $dest (already there)"; exit 0; fi
mkdir -p "$dest"
cp -r "$src/SKILL.md" "$src/LICENSE" "$src/README.md" "$src/references" "$src/scripts" "$dest/"
if [ -f "$src/engine.tar.xz" ]; then tar xJf "$src/engine.tar.xz" -C "$dest" --no-same-owner; else cp -r "$src/engine" "$dest/"; fi
chmod +x "$dest/engine/gradlew"
echo "working copy: $dest"
