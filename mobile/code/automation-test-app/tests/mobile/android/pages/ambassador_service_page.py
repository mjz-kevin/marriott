from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorServicePage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    CTA_BUTTON = LOCATOR.ANDROID_ID('primaryCTA')
    PAGE_SCROLL_VIEW = LOCATOR.ANDROID_ID('pageScroll')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '大使服务'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_image_at_the_top(self):
        self.swipe.swipe_to_top()
        return self.generate_image(locator=self.PAGE_SCROLL_VIEW)

    def get_image_at_the_bottom(self):
        self.swipe.swipe_to_bottom()
        return self.generate_image(locator=self.PAGE_SCROLL_VIEW)
