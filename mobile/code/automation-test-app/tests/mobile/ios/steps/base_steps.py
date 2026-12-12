import os
import time
import json
from tests.utils.logger import logger
from pytest_bdd import given, parsers
from pathlib import Path
from loguru import logger

@given("setup mitmproxy rule {mockLoginSuccessRule}")
@given(parsers.parse("setup mitmproxy rule {rule_name}"))
def setup_mitmproxy_rule(rule_name):
    config = {"rules": [rule_name]}
    control_file = (
        Path(__file__).resolve().parents[2]
        / "android"
        / "mockAPIs"
        / ".current_mock_rules.json"
    )
    control_file.write_text(json.dumps(config, indent=2), encoding="utf-8")
    logger.info(f"📌 Activated mock rule: {rule_name}")


class BaseSteps:
    def __init__(self):
        logger.info("=========BaseSteps: init")

    @staticmethod
    def take_screenshot(driver, name="screenshot"):
        timestamp = int(time.time())
        filename = f"screenshots/{name}_{timestamp}.png"
        os.makedirs("screenshots", exist_ok=True)
        driver.save_screenshot(filename)
        logger.info(" take screenshot! ")
        return filename
