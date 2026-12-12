from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LoginActivateAccountPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('ActivateAccountPageTitle')
    CLOSE_BUTTON = LOCATOR(value='关闭')
    CTA_BUTTON = LOCATOR.ANDROID_ID('continueButton')
    MEMBER_INPUT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="memberNumberField"]//android.widget.EditText',
    )
    MEMBER_ICON = LOCATOR.ANDROID_ID('memberNumberFieldIcon')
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
    DATA_PRIVACY_BUTTON = LOCATOR.ANDROID_ID('dataPrivacyLink')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '激活个人账户'
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            assert self._wait_until_displayed(self.CUSTOMER_SUPPORT_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def click_member_icon(self):
        assert self._click(self.MEMBER_ICON)

    def is_forget_member_number_sheet_displayed(self) -> bool:
        try:
            assert self._wait_until_displayed(self.locator.text('忘记会员编号？'))
            assert self._wait_until_displayed(self.locator.text('通过电子邮件查询您的会员编号。'))
            return True
        except AssertionError as e:
            logger.error(f'Not display Forget member number sheet[{self.page_name}]: {e}')
            return False
