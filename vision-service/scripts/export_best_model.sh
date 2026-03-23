#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_MODEL="${1:-$ROOT_DIR/runs/fiducial-yolov8n/weights/best.pt}"
TARGET_MODEL="$ROOT_DIR/models/fiducial.pt"

if [[ ! -f "$SOURCE_MODEL" ]]; then
  echo "Source model not found: $SOURCE_MODEL" >&2
  exit 1
fi

cp "$SOURCE_MODEL" "$TARGET_MODEL"
echo "Copied model to $TARGET_MODEL"
