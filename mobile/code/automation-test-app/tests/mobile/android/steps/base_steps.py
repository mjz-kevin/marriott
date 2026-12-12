import os
import time
import json
from tests.mobile.android.utils.generate_context import Context
from pytest_bdd import given, parsers, when
from pathlib import Path
from tests.utils.logger import logger


@given("setup mitmproxy rule {mockLoginSuccessRule}")
@given(parsers.parse("setup mitmproxy rule {rule_name}"))
def setup_mitmproxy_rule(context:Context, rule_name):
    if context.mock_api is False :
        return
    # 写入控制文件，激活指定规则
    config = {"rules": [rule_name]}
    CONTROL_FILE = Path("tests/mobile/android/mockAPIs/.current_mock_rules.json")
    CONTROL_FILE.write_text(json.dumps(config, indent=2), encoding="utf-8")
    logger.info(f"📌 Activated mock rule: {rule_name}")


@when(parsers.parse("sleep {times} seconds"))
def sleep(driver, times):
    time.sleep(int(times))
    logger.info(f" sleep {times} seconds ")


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
