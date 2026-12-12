#!/usr/bin/env bash
# Download/update Payload CMS docs and source.
# If docs already exist, updates directly. Otherwise prompts (interactive) or skips (CI).

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

PAYLOAD_DOCS="$ROOT_DIR/docs/payload_docs"
PAYLOAD_SRC="$ROOT_DIR/docs/payload_src"

PAYLOAD_VERSION=$(pnpm list payload --depth 0 --json 2>/dev/null | node -e "const d=JSON.parse(require('fs').readFileSync('/dev/stdin','utf8')); console.log(d[0].dependencies.payload.version)")
PAYLOAD_TAG="v$PAYLOAD_VERSION"

# First-time only: prompt or skip
if [ ! -d "$PAYLOAD_DOCS" ] && [ ! -d "$PAYLOAD_SRC" ]; then
  if [ ! -t 0 ]; then
    echo "Non-interactive shell detected — skipping Payload docs & source download."
    exit 0
  fi
  read -r -p "Download Payload docs & source? [Y/n] " answer
  if [[ "${answer:-Y}" =~ ^[Nn]$ ]]; then
    echo "Skipping."
    exit 0
  fi
fi

# Download/update docs
echo "Downloading Payload docs..."
"$SCRIPT_DIR/download-docs-full.js"

# Clone or update source
if [ -d "$PAYLOAD_SRC/.git" ]; then
  echo "Updating payload source to $PAYLOAD_TAG..."
  cd "$PAYLOAD_SRC"
  git fetch --depth 1 origin tag "$PAYLOAD_TAG" 2>/dev/null || { echo "Warning: tag $PAYLOAD_TAG not found, keeping current checkout."; exit 0; }
  git checkout "$PAYLOAD_TAG"
else
  echo "Cloning payload source at $PAYLOAD_TAG..."
  git clone --depth 1 --branch "$PAYLOAD_TAG" https://github.com/payloadcms/payload "$PAYLOAD_SRC" 2>/dev/null || {
    echo "Warning: tag $PAYLOAD_TAG not found, cloning default branch."
    git clone --depth 1 https://github.com/payloadcms/payload "$PAYLOAD_SRC"
  }
fi
