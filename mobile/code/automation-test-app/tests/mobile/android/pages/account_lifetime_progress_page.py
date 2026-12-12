from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountLifetimeProgressPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    SHARE_BUTTON = LOCATOR.ANDROID_ID('shareButton')
    CTA_BUTTON = LOCATOR.ANDROID_ID('gotItButton')
    CONTENT_VIEW = LOCATOR.ANDROID_ID('pageScroll')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '终生会籍资格'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SHARE_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def click_share_button(self):
        assert self._click(self.SHARE_BUTTON)

    def click_get_it_button(self):
        assert self._click(self.CTA_BUTTON)

    def get_content_image(self):
        return self.generate_image(locator=self.CONTENT_VIEW)

    # --------- Share sheet --------
    def get_share_sheet_image(self):
        assert self._wait_until_displayed(self.TITLE)
        assert self._get_text(self.TITLE) == '分享您的成绩'
        return self.generate_image(locator=LOCATOR.ANDROID_ID('shareButton').parent)