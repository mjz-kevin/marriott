# tests/conftest.py
import os
from io import BytesIO
from typing import Optional
import pytest
from pathlib import Path
from selenium.webdriver.remote.webdriver import WebDriver
from tests.mobile.android.pages.login_page import LoginPage
from tests.mobile.android.pages.landing_page import LandingPage
from tests.utils.adb_utils import (
    set_device_proxy,
    clear_device_proxy,
    is_android_emulator,
    restart_android_emulator,
)
from tests.utils.mitmproxy_manager import start_mitmproxy
from tests.utils.logger import logger
from tests.mobile.common.user_type import UserType
from PIL import Image
from tests.utils.image_comparator import ImageComparator
from tests.mobile.android.utils.teardown_task import case_teardown
import allure
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android.utils.app_operations import kill_app, launch_app

_logged_in_user_key = pytest.StashKey[Optional[UserType]]()


@pytest.fixture(autouse=True, scope="session")
def session_config_android(request):
    """Session 级初始化/清理，记录当前登录用户状态。"""
    request.config.stash[_logged_in_user_key] = None
    logger.info("Android session setup!")
    device_id = os.environ.get("DEVICE_ID")
    if is_android_emulator(device_id):
        restart_android_emulator(device_id)

    yield
    logger.info("Android session teardown!")


@pytest.fixture(autouse=True, scope="function")
def config_api_proxy(request):
    if "mockAPI" not in request.node.keywords:
        yield None
        return

    mock_dir = Path(__file__).parent / "mockAPIs"
    control_file = mock_dir / ".current_mock_rules.json"
    control_file.write_text('{"rules": []}', encoding="utf-8")
    script_path = mock_dir / "mock_api.py"
    device_id = os.environ.get("DEVICE_ID")
    proxy_set = False

    try:
        with start_mitmproxy(script_path=script_path, port=8080) as proxy_info:
            proxy_host = (
                "10.0.2.2"
                if device_id and device_id.startswith("emulator")
                else proxy_info["host"]
            )
            proxy_set = set_device_proxy(
                proxy_host, proxy_info["port"], serial=device_id
            )
            if not proxy_set:
                raise RuntimeError("Failed to set device proxy for mock API")

            logger.info(f"Device proxy enabled: {proxy_host}:{proxy_info['port']}")
            yield proxy_info
    finally:
        if proxy_set:
            clear_device_proxy(serial=device_id)
        control_file.unlink(missing_ok=True)


@pytest.fixture(autouse=True, scope="function")
def driver(request):
    logger.info("function driver setup!")
    logged_in_user = request.config.stash[_logged_in_user_key]
    set_reset_flag = "resetAPP" in request.node.keywords
    only_launch_app = True if "onlyLaunchApp" in request.node.keywords else False
    # Check for user type markers,only enable by first user type
    for marker in request.node.own_markers:
        if UserType.contains(marker.name):
            request_user = UserType.get(marker.name)
            break
    else:
        request_user = UserType.guest

    need_reset = get_need_reset(set_reset_flag, logged_in_user, request_user)
    driver = launch_app(need_reset)
    # Set the logged-in user after app launch
    user_id = os.getenv(request_user.env_acc_no)
    user_pwd = os.getenv(request_user.env_pwd)
    with allure.step('[Setup] Automated run in conftest'):
        if only_launch_app:
            LandingPage(driver)
        elif need_reset:
            logger.info(f'Login with {request_user}')
            login(driver, request_user, user_id, user_pwd)
        else:
            ...
    # 数据处理
    request.config.stash[_logged_in_user_key] = request_user  # save current user type
    context = request.getfixturevalue("context")  # type:Context
    context.user_info.user_type = request_user
    context.user_info.user_id = user_id
    context.user_info.user_pwd = user_pwd
    context.app_info.app_name = os.getenv('APP_NAME', context.app_info.app_name)
    context.app_info.app_package = os.getenv('APP_PACKAGE', context.app_info.app_package)
    request.node._login_info = context.user_info.model_dump()

    yield driver
    logger.info("case teardown!")
    case_teardown(driver, context)
    logger.info("driver teardown!")
    kill_app(driver)
    driver.quit()


@pytest.fixture(autouse=True, scope="function")
def context(request):
    res = Context()
    if "mockAPI" in request.node.keywords:
        res.mock_api = True
    if "needRecord" in request.node.keywords:
        res.need_record = True

    return res


def get_need_reset(set_reset_flag, logged_in_user, request_user) -> bool:
    if set_reset_flag:
        return True
    if logged_in_user != request_user:
        return True
    if request_user == UserType.guest:
        return True
    return False


def login(driver: WebDriver, request_user: UserType, user_id, user_pwd):
    landing_page = LandingPage(driver)
    with allure.step('agree privacy policy'):
        landing_page.agree_privacy_policy()
    if request_user == UserType.guest:
        with allure.step('go to home page'):
            landing_page.go_to_home_page()
        return
    else:
        with allure.step('go to login page and login'):
            landing_page.go_to_login_page()
            login_page = LoginPage(driver)
            login_page.submit_login(user_id, user_pwd)


@pytest.fixture
def visual_check():
    """
    用法：
        visual_check("homepage", screenshot_image)
    """
    comparator = ImageComparator(
        baseline_dir="tests/mobile/android/visual_check/baselines",
        output_dir="tests/mobile/android/visual_check/output/visual_diffs",
        threshold=0.97,
    )

    def _check(name: str, actual: Image.Image):
        result = comparator.compare(name, actual)
        logger.info(f'Visual check result: {result["passed"]}')

        def _to_png_bytes(img: Image.Image) -> bytes:
            buf = BytesIO()
            img.save(buf, format="PNG")
            return buf.getvalue()

        # attach expected（baseline）
        if result["baseline_image"]:
            allure.attach(
                _to_png_bytes(result["baseline_image"]),
                name=f"{name}_expected",
                attachment_type=allure.attachment_type.PNG,
            )
        # attach actual
        allure.attach(
            _to_png_bytes(actual),
            name=f"{name}_actual",
            attachment_type=allure.attachment_type.PNG,
        )
        # attach diff（仅失败时有）
        if result["diff_path"]:
            with open(result["diff_path"], "rb") as f:
                allure.attach(
                    f.read(),
                    name=f"{name}_diff",
                    attachment_type=allure.attachment_type.PNG,
                )
        assert result["passed"], result["message"]

    return _check
