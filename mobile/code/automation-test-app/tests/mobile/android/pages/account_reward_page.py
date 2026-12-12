from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountRewardPage(BasePages):
    TITLE = LOCATOR.ANDROID_TEXT('礼赏')
    BACK_BUTTON = LOCATOR(value='返回')
    NUA_TITLE_TEXT = LOCATOR.XPATH('//android.widget.TextView[@resource-id="sectionTitle" and @text="房晚升级奖励"]')
    NUA_TEXT = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rewardName" and contains(@text,"房晚升级奖励")]')
    NUA_EXPIRY_TEXT = NUA_TEXT.join('/following-sibling::android.widget.TextView[@resource-id="rewardsExpiryDate"]')

    FNA_TITLE_TEXT = LOCATOR.XPATH('//android.widget.TextView[@resource-id="sectionTitle" and @text="免费住宿券"]')
    FNA_TEXT = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rewardName" and contains(@text,"免费住宿券")]')
    FNA_EXPIRY_TEXT = FNA_TEXT.join('/following-sibling::android.widget.TextView[@resource-id="rewardsExpiryDate"]')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.NUA_TITLE_TEXT)
            assert self._wait_until_displayed(self.FNA_TITLE_TEXT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_nua_display(self):
        try:
            assert self._wait_until_displayed(self.NUA_TEXT)
            assert self._wait_until_displayed(self.NUA_EXPIRY_TEXT)
            return True
        except AssertionError as e:
            logger.debug(f'NUA is not display in Page [{self.page_name}]: {e}')
            return False

    def is_fna_display(self):
        try:
            assert self._wait_until_displayed(self.FNA_TEXT)
            assert self._wait_until_displayed(self.FNA_EXPIRY_TEXT)
            return True
        except AssertionError as e:
            logger.debug(f'FNA is not display in Page [{self.page_name}]: {e}')
            return False
