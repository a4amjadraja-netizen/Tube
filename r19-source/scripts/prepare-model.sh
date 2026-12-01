#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
model=app/src/main/assets/models/ggml-tiny-q5_1.bin
expected=2827a03e495b1ed3048ef28a6a4620537db4ee51
mkdir -p "$(dirname "$model")"
if [[ -f "$model" ]] && printf '%s  %s\n' "$expected" "$model" | sha1sum -c --status; then
  echo 'Using verified existing Whisper model'
  exit 0
fi
trap 'rm -f "$model.part"' EXIT
curl --fail --location --retry 4 --retry-delay 2 --connect-timeout 30 --output "$model.part" 'https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin'
printf '%s  %s\n' "$expected" "$model.part" | sha1sum -c -
mv -f "$model.part" "$model"
