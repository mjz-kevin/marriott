from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountWalletPage(BasePages):
    TITLE = LOCATOR.ANDROID_TEXT('钱包')
    SHOW_QRCODE_BUTTON = LOCATOR.ANDROID_TEXT('出示会员码')
    REWARD_BUTTON = LOCATOR.ANDROID_TEXT('礼赏')
    PAYMENT_INFO_BUTTON = LOCATOR.ANDROID_TEXT('付款方式')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.SHOW_QRCODE_BUTTON)
            assert self._wait_until_displayed(self.REWARD_BUTTON)
            assert self._wait_until_displayed(self.PAYMENT_INFO_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_reward_page(self):
        assert self._click(self.REWARD_BUTTON)

    def go_to_payment_info_page(self):
        assert self._click(self.PAYMENT_INFO_BUTTON)
