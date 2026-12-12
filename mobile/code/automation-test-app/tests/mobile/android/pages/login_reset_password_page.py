from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LoginResetPasswordPage(BasePages):
    TITLE = LOCATOR.XPATH('//*[ends-with(@resource-id,"collapsable_header_large_text_view")]')
    CLOSE_BUTTON = LOCATOR(value='返回')
    CTA_BUTTON = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_bonvoy_button")]')
    VERIFICATION_CODE_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"verification_code_text_input_edit_text")]')
    RESEND_CHANGE_VERIFICATION_TYPE_TEXT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"resend_change_verification_type_text_view")]')
    NEW_PASSWORD_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"new_password_edit_text")]')
    CONFIRM_PASSWORD_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"confirm_change_password_edit_text")]')

    CUSTOMER_SUPPORT_BUTTON = LOCATOR.ANDROID_TEXT('客户支持')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '更改密码'
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            assert self._wait_until_displayed(self.CUSTOMER_SUPPORT_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def click_send_reset_password_link_by_email(self):
        assert self._click(self.RESEND_CHANGE_VERIFICATION_TYPE_TEXT)

    def is_resend_password_link_by_email_sheet_display(self) -> bool:
        try:
            assert self._wait_until_displayed(self.locator.text('通过电子邮件重置密码'))
            assert self._wait_until_displayed(self.locator.text('密码重置说明将发送至您的电子邮箱。选择“继续”将退出本页面。'))
            assert self._wait_until_displayed(self.locator.text('返回'))
            assert self._wait_until_displayed(self.locator.text('继续'))
            return True
        except AssertionError as e:
            logger.error(f'Not display resend_password_link_by_email_sheet [{self.page_name}]: {e}')
            return False
