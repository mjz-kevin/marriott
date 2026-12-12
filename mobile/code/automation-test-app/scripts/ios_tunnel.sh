#!/usr/bin/env bash
# Appium 3 + iOS 17+ real device: start USB tunnel (requires admin password).
# Keep this terminal open while running iOS Appium tests.
set -euo pipefail
echo "Starting Appium XCUITest tunnel (sudo required)..."
echo "Leave this running; then run pytest with --app-platform=ios"
exec sudo appium driver run xcuitest tunnel-creation
