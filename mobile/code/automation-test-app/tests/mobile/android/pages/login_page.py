import time
from tests.utils.logger import logger
from ._base_pages import BasePages
import allure
from tests.mobile.common.locator import LOCATOR


class LoginPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    CLOSE_BUTTON = LOCATOR(value='关闭')
    TO_SIGNIN_BUTTON = LOCATOR.ANDROID_TEXT('加入万豪旅享家')
    USER_ID_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="emailField"]//android.widget.EditText'
    )
    USER_PWD_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="passwordField"]//android.widget.EditText',
    )
    LOGIN_BUTTON = LOCATOR.XPATH(
        '//android.view.View[@resource-id="signInButton"]//android.widget.Button',
    )
    ACTIVATE_BUTTON = LOCATOR.ANDROID_ID('needToActivateAccountLink')
    HELP_BUTTON = LOCATOR.ANDROID_ID('needHelpLink')
    DATA_PRIVACY_BUTTON = LOCATOR.ANDROID_ID('dataPrivacyLink')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '登录'
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.TO_SIGNIN_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def input_userid_and_pwd(self, userid, pwd):
        assert self._input_text(self.USER_ID_INPUT, userid, name="input user id")
        assert self._input_text(self.USER_PWD_INPUT, pwd, name="input user password")

    def submit_login(self, userid, pwd):
        with allure.step('login'):
            self.input_userid_and_pwd(userid, pwd)
            self._click(self.LOGIN_BUTTON, name="click Login Button")
            time.sleep(5)

            # if still on login page, try again
            is_login_display = self._is_element_displayed(
                self.LOGIN_BUTTON, timeout=3, name="check Login Button displayed"
            )
            if is_login_display:
                try:
                    self.input_userid_and_pwd(userid, pwd)
                    self._click(self.LOGIN_BUTTON, name="click Login Button")
                except Exception as e:
                    logger.error(e)
                    pass

    def go_to_signin_page(self):
        assert self._click(self.TO_SIGNIN_BUTTON)

    def go_to_activate_account_page(self):
        assert self._click(self.ACTIVATE_BUTTON)

    def go_to_need_to_help(self):
        assert self._click(self.HELP_BUTTON)

    def go_to_data_privacy(self):
        assert self._click(self.DATA_PRIVACY_BUTTON)

    def go_to_forget_password_on_need_help_page(self):
        assert self._wait_until_displayed(self.locator.id('needHelpPageTitle'))
        assert self._click(self.locator.id('forgotPasswordLink'))

    def go_to_forget_member_number_on_need_help_page(self):
        assert self._wait_until_displayed(self.locator.id('needHelpPageTitle'))
        assert self._click(self.locator.id('forgotMemberNumberLink'))

    def click_forget_email_on_need_help_page(self):
        assert self._wait_until_displayed(self.locator.id('needHelpPageTitle'))
        assert self._click(self.locator.id('forgotEmailLink'))

    def click_customer_support_on_need_help_page(self):
        assert self._wait_until_displayed(self.locator.id('needMoreHelpLink'))
        assert self._click(self.locator.id('needMoreHelpLink'))
