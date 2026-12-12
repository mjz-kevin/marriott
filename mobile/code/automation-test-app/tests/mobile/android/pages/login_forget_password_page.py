from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LoginForgetPasswordPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('resetPasswordPageTitle')
    CLOSE_BUTTON = LOCATOR(value='关闭')
    CTA_BUTTON = LOCATOR.ANDROID_ID('submitButton')
    MEMBER_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="memberField"]//android.widget.EditText',
    )
    FIRST_NAME_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="firstNameField"]//android.widget.EditText',
    )
    LAST_NAME_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="lastNameField"]//android.widget.EditText',
    )
    COUNTRY_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="countryField"]//android.widget.EditText',
    )
    CUSTOMER_SUPPORT_BUTTON = LOCATOR.ANDROID_ID('visitHelpCenterLink')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '重设密码'
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            assert self._wait_until_displayed(self.CUSTOMER_SUPPORT_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def input_fields(self, *, account, first_name, last_name, country='中国'):
        assert self._input_text(self.MEMBER_INPUT, account)
        assert self._input_text(self.FIRST_NAME_INPUT, first_name)
        assert self._input_text(self.LAST_NAME_INPUT, last_name)
        if country != '中国':
            ...
        assert self._click(self.CTA_BUTTON)
