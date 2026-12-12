import os
import subprocess
from typing import Optional
import pytest
from pathlib import Path
from dotenv import load_dotenv
from appium import webdriver
from appium.options.ios import XCUITestOptions
from tests.mobile.common.user_type import UserType
from tests.mobile.ios.pages.account_page import AccountPage
from tests.mobile.ios.pages.home_page import HomePage
from tests.mobile.ios.pages.landing_page import LandingPage
from tests.mobile.android.steps.base_steps import BaseSteps
from tests.utils.mitmproxy_manager import start_mitmproxy
from tests.utils.logger import logger

PROJECT_ROOT = Path(__file__).resolve().parents[3]
_logged_in_user_key = pytest.StashKey[Optional[UserType]]()


def _resolve_app_path() -> Path | None:
    app_path = os.getenv("APP_PATH")
    if not app_path:
        return None
    path = Path(app_path).expanduser()
    if not path.is_absolute():
        path = PROJECT_ROOT / path
    resolved = path.resolve()
    if not resolved.exists():
        raise FileNotFoundError(f"APP_PATH not found: {resolved}")
    return resolved


def _is_app_installed(bundle_id: str, device_id: str) -> bool:
    if not bundle_id or not device_id:
        return False
    try:
        result = subprocess.run(
            [
                "xcrun",
                "devicectl",
                "device",
                "info",
                "apps",
                "--device",
                device_id,
            ],
            capture_output=True,
            text=True,
            timeout=30,
            check=False,
        )
        return bundle_id in result.stdout
    except Exception as exc:
        logger.warning(f"Could not check if {bundle_id} is installed: {exc}")
        return False


def _load_ios_env():
    env_name = os.getenv("ENV", "lle").lower()
    env_file = (
        Path(__file__).resolve().parents[3] / "config" / "env" / f".env.ios.{env_name}"
    )
    if not env_file.exists():
        raise FileNotFoundError(f"Environment file {env_file} not found!")
    load_dotenv(dotenv_path=env_file, override=True)
    logger.info(f"Loaded env file: {env_file}")


@pytest.fixture(autouse=True, scope="session")
def session_config_ios(request):
    _load_ios_env()
    request.config.stash[_logged_in_user_key] = None
    logger.info("iOS session setup!")
    yield
    logger.info("iOS session teardown!")


@pytest.fixture
def steps(driver):
    class StepContainer:
        def __init__(self, driver):
            self.driver = driver

    return StepContainer(driver)


@pytest.fixture(autouse=True, scope="function")
def context(request):
    from tests.mobile.android.utils.generate_context import Context

    res = Context()
    if "mockAPI" in request.node.keywords:
        res.mock_api = True
    if "needRecord" in request.node.keywords:
        res.need_record = True
    return res


@pytest.hookimpl(hookwrapper=True, tryfirst=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    rep = outcome.get_result()
    if rep.when == "call":
        setattr(item, "rep_call", rep)


@pytest.fixture(autouse=True, scope="function")
def driver(request):
    logger.info("function setup!")

    logged_in_user = request.config.stash[_logged_in_user_key]
    need_reset = "resetAPP" in request.node.keywords
    request_user = UserType.guest

    for marker in request.node.own_markers:
        if UserType.contains(marker.name):
            request_user = UserType.get(marker.name)
            break

    if logged_in_user != request_user:
        need_reset = True

    user_id = os.getenv(request_user.env_acc_no)
    user_pwd = os.getenv(request_user.env_pwd)

    test_driver = launch_app(need_reset, request_user, user_id, user_pwd)
    request.config.stash[_logged_in_user_key] = request_user

    yield test_driver
    logger.info("function teardown!")
    rep = getattr(request.node, "rep_call", None)
    if rep and rep.failed:
        test_name = request.node.name
        BaseSteps.take_screenshot(test_driver, name=test_name)
        logger.info(f"Test failed! Screenshot saved for {test_name}")
    kill_app(test_driver)
    test_driver.quit()


@pytest.fixture(autouse=True, scope="function")
def configAPIProxy(request):
    if "mockAPI" not in request.node.keywords:
        yield
        return

    mock_dir = Path(__file__).parent.parent / "android" / "mockAPIs"
    control_file = mock_dir / ".current_mock_rules.json"
    control_file.write_text('{"rules": []}', encoding="utf-8")

    script_path = mock_dir / "mock_api.py"
    try:
        with start_mitmproxy(script_path=script_path, port=8080) as proxy_info:
            yield proxy_info
    finally:
        control_file.unlink(missing_ok=True)


def launch_app(need_reset, request_user=UserType.guest, user_id=None, user_pwd=None):
    bundle_id = os.getenv("BUNDLE_ID")
    appium_server_url = os.getenv("APPIUM_SERVER_URL", "http://localhost:4723")
    device_id = os.getenv("DEVICE_ID")

    options = XCUITestOptions()
    options.platform_name = "iOS"
    options.automation_name = "XCUITest"
    options.device_name = os.getenv("DEVICE_NAME", "iPhone")
    options.udid = device_id
    options.bundle_id = bundle_id
    options.no_reset = True
    options.set_capability("newCommandTimeout", 600)

    if xcode_org_id := os.getenv("XCODE_ORG_ID"):
        options.set_capability("xcodeOrgId", xcode_org_id)
    if signing_identity := os.getenv("XCODE_SIGNING_IDENTITY"):
        options.set_capability("xcodeSigningIdentity", signing_identity)
    if wda_bundle_id := os.getenv("WDA_BUNDLE_ID"):
        options.set_capability("updatedWDABundleId", wda_bundle_id)
    options.set_capability("allowProvisioningUpdates", True)
    options.set_capability("wdaLaunchTimeout", 180000)
    options.set_capability("usePrebuiltWDA", True)
    options.set_capability("showXcodeLog", True)

    driver = webdriver.Remote(appium_server_url, options=options)

    if need_reset and bundle_id:
        logger.info(f"resetAPP: kill and relaunch {bundle_id}")
        try:
            driver.terminate_app(bundle_id)
        except Exception as exc:
            logger.debug(f"terminate_app skipped: {exc}")
        driver.activate_app(bundle_id)

    home_page = HomePage(driver)
    landing_page = LandingPage(driver)
    account_page = AccountPage(driver)

    if request_user != UserType.guest and user_id and user_pwd:
        current_account = account_page.get_logged_in_account_number()
        expected_account = str(user_id).strip()

        if current_account == expected_account:
            logger.info(f"Already logged in as expected user {expected_account}")
            account_page.switch_to_home_tab()
        else:
            if current_account:
                logger.info(
                    f"Switching user: logged in as {current_account}, "
                    f"need {expected_account}"
                )
                account_page.logout()

            account_page.login(user_id, user_pwd)

        home_page.wait_until_clickable(
            home_page.FIND_HOTEL_BUTTON, name="wait Find Hotel Button"
        )

    return driver


def kill_app(driver):
    bundle_id = os.getenv("BUNDLE_ID")
    if bundle_id:
        driver.terminate_app(bundle_id)
