import time
from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class LoginPage(BasePages):
    USER_ID_INPUT = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeTextField[`name == "emailField"`]',
    )
    USER_PWD = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeSecureTextField[`name == "passwordField"`]',
    )
    LOGIN_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "signInButton",
    )

    def __init__(self, driver):
        super().__init__(driver)

    def input_userid_and_pwd(self, userid, pwd):
        self.input_text(self.USER_ID_INPUT, userid, name="input user id")
        self.input_text(self.USER_PWD, pwd, name="input user password")

    def submit_login(self, userid, pwd):
        self.input_userid_and_pwd(userid, pwd)
        self.click(self.LOGIN_BUTTON, name="click Login Button")
        time.sleep(5)

        is_login_display = self.is_element_displayed(
            self.LOGIN_BUTTON, timeout=3, name="check Login Button displayed"
        )
        if is_login_display:
            self.input_userid_and_pwd(userid, pwd)
            self.click(self.LOGIN_BUTTON, name="click Login Button")
