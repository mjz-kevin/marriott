from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorExperiencesPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    CTA_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@text="保存"]/following-sibling::android.widget.Button')
    PAGE_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '精彩体验'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_content_image(self):
        self.swipe.swipe_to_top()
        return self.generate_image(locator=self.PAGE_VIEW)
