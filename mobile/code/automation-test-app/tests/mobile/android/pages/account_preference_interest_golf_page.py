from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceInterestGolfPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitle')
    BACK_BUTTON = LOCATOR(value='返回')
    CTA_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '高尔夫'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '你对高尔夫有多大兴趣？'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
