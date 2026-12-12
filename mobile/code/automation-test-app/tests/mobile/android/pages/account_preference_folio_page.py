from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceFolioPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitle')
    BACK_BUTTON = LOCATOR(value='返回')
    SAVE_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '账单送达'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '请告知我们您愿意通过何种方式接收万豪账单。'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SAVE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
