import os
from appium import webdriver
from appium.webdriver.webdriver import WebDriver
from appium.options.android import UiAutomator2Options
from tests.utils.adb_utils import (
    run_adb_command,
    clear_app_data,
)
from tests.settings import SETTINGS
import allure


def launch_app(need_reset):
    allure.step("Launch app")
    app_package = os.environ["APP_PACKAGE"]
    appium_url = os.getenv("APPIUM_SERVER_URL", SETTINGS.appium_server)
    device_id = os.environ["DEVICE_ID"]
    # 强杀残留进程
    run_adb_command(["-s", device_id, "shell", "am", "force-stop", app_package])
    if need_reset:
        clear_app_data(app_package, device_id)
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.device_name = device_id
    options.udid = device_id
    options.app_package = app_package
    options.no_reset = not need_reset
    options.new_command_timeout = 600
    return webdriver.Remote(command_executor=appium_url, options=options)


def kill_app(driver):
    app_package = os.getenv("APP_PACKAGE")
    device_id = os.getenv("DEVICE_ID")
    driver.terminate_app(app_package)
    run_adb_command(["-s", device_id, "shell", "am", "force-stop", app_package])


def terminate_app(driver: WebDriver):
    app_package = os.getenv("APP_PACKAGE")
    assert app_package
    driver.terminate_app(app_package)


def activate_app(driver: WebDriver):
    app_package = os.getenv("APP_PACKAGE")
    assert app_package
    driver.activate_app(app_package)
