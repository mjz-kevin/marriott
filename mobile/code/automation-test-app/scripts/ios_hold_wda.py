#!/usr/bin/env python3
"""Keep an Appium session open so WebDriverAgent stays running on the device."""
import os
import signal
import sys
import time
from pathlib import Path

from dotenv import load_dotenv

ROOT = Path(__file__).resolve().parents[1]
load_dotenv(ROOT / "config" / "env" / ".env.ios.lle", override=True)

from appium import webdriver
from appium.options.ios import XCUITestOptions


def main() -> None:
    opts = XCUITestOptions()
    opts.platform_name = "iOS"
    opts.udid = os.environ["DEVICE_ID"]
    opts.bundle_id = os.environ["BUNDLE_ID"]
    opts.no_reset = True
    opts.set_capability("newCommandTimeout", 86400)
    if org := os.getenv("XCODE_ORG_ID"):
        opts.set_capability("xcodeOrgId", org)
    if wda := os.getenv("WDA_BUNDLE_ID"):
        opts.set_capability("updatedWDABundleId", wda)
    opts.set_capability("wdaLaunchTimeout", 180000)
    opts.set_capability("usePrebuiltWDA", True)
    opts.set_capability("allowProvisioningUpdates", True)

    driver = webdriver.Remote(
        os.getenv("APPIUM_SERVER_URL", "http://127.0.0.1:4723"), options=opts
    )
    print(f"WDA session active: {driver.session_id}", flush=True)
    print("Press Ctrl+C to stop WDA.", flush=True)

    def _stop(*_args):
        try:
            driver.quit()
        finally:
            sys.exit(0)

    signal.signal(signal.SIGINT, _stop)
    signal.signal(signal.SIGTERM, _stop)
    while True:
        time.sleep(60)


if __name__ == "__main__":
    main()
