from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LoginNeedToHelpPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('needHelpPageTitle')
    CLOSE_BUTTON = LOCATOR(value='关闭')

    FORGET_PASSWORD_BUTTON = LOCATOR.ANDROID_ID('forgotPasswordLink')
    FORGET_MEMBER_NUMBER_BUTTON = LOCATOR.ANDROID_ID('forgotMemberNumberLink')
    FORGET_EMAIL_BUTTON = LOCATOR.ANDROID_ID('forgotEmailLink')
    HELP_BUTTON = LOCATOR.ANDROID_ID('needMoreHelpLink')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '需要帮助登录？'
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_forget_password(self):
        assert self._click(self.FORGET_PASSWORD_BUTTON)

    def go_to_forget_member_number(self):
        assert self._click(self.FORGET_MEMBER_NUMBER_BUTTON)

    def click_forget_email(self):
        assert self._click(self.FORGET_EMAIL_BUTTON)

    def click_customer_support(self):
        assert self._click(self.HELP_BUTTON)
