#!/usr/bin/env bash
# Rebuild and install WebDriverAgent on the iPhone in config/env/.env.ios.lle
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# shellcheck disable=SC1091
source "$ROOT/config/env/.env.ios.lle" 2>/dev/null || true

: "${DEVICE_ID:?Set DEVICE_ID in config/env/.env.ios.lle}"
: "${XCODE_ORG_ID:?Set XCODE_ORG_ID in config/env/.env.ios.lle}"
: "${WDA_BUNDLE_ID:?Set WDA_BUNDLE_ID in config/env/.env.ios.lle}"

WDA_PROJ="${WDA_PROJECT:-$HOME/.appium/node_modules/appium-xcuitest-driver/node_modules/appium-webdriveragent/WebDriverAgent.xcodeproj}"
SIGN_ID="${XCODE_SIGNING_IDENTITY:-Apple Development}"
SIGN_ID="${SIGN_ID%\"}"
SIGN_ID="${SIGN_ID#\"}"

echo "Building WDA for device ${DEVICE_ID} (team ${XCODE_ORG_ID})..."
xcodebuild build-for-testing \
  -project "$WDA_PROJ" \
  -scheme WebDriverAgentRunner \
  -destination "id=${DEVICE_ID}" \
  -allowProvisioningUpdates \
  DEVELOPMENT_TEAM="${XCODE_ORG_ID}" \
  CODE_SIGN_IDENTITY="${SIGN_ID}" \
  PRODUCT_BUNDLE_IDENTIFIER="${WDA_BUNDLE_ID}"

echo "Installing WDA test runner on device (trust cert on phone if prompted)..."
xcodebuild test-without-building \
  -project "$WDA_PROJ" \
  -scheme WebDriverAgentRunner \
  -destination "id=${DEVICE_ID}" \
  DEVELOPMENT_TEAM="${XCODE_ORG_ID}" \
  PRODUCT_BUNDLE_IDENTIFIER="${WDA_BUNDLE_ID}"

echo "Done. On iPhone: 设置 → 通用 → VPN与设备管理 → 信任开发者证书，然后重跑 Appium 测试。"
