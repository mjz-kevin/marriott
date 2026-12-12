from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LandingWelcomePage(BasePages):
    LOGIN_BUTTON = LOCATOR.ANDROID_TEXT('登录')
    SIGNIN_BUTTON = LOCATOR.ANDROID_TEXT('免费注册')
    CONTINUE_AS_GUEST_BUTTON = LOCATOR.ANDROID_TEXT('以访客模式继续')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.LOGIN_BUTTON)
            assert self._wait_until_displayed(self.CONTINUE_AS_GUEST_BUTTON)
            assert self._wait_until_displayed(self.CONTINUE_AS_GUEST_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in page [{self.page_name}]: {e}')
            return False

    def go_to_login_page(self):
        assert self._click(self.LOGIN_BUTTON, name="click Login Button")

    def go_to_signin_page(self):
        assert self._click(self.SIGNIN_BUTTON, name="click Sign in Button")

    def go_to_home_page(self):
        assert self._click(self.CONTINUE_AS_GUEST_BUTTON, name="click Continue as Guest Button")
