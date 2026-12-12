import time
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class CountryRegionPage(BasePages):
    TITLE = LOCATOR.ANDROID_TEXT('国家／地区')
    CLOSE_BUTTON = LOCATOR.ANDROID_TEXT('取消')
    SEARCH_INPUT = LOCATOR.CLASS('android.widget.EditText')
    FULL_PAGE = LOCATOR.XPATH('//*[ends-with(@resource-id,"design_bottom_sheet")]')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.SEARCH_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_china_image(self):
        return self.generate_image(locator=self.FULL_PAGE)

    def get_image(self):
        # todo
        return self.generate_image(locator=self.FULL_PAGE)

    def search(self, content):
        assert self._input_text(self.SEARCH_INPUT, content)
        time.sleep(3)

    def switch_region(self, region):
        if not self._wait_until_displayed(LOCATOR.ANDROID_TEXT(region), timeout=5):
            self.search(region)
        assert self._click(LOCATOR.ANDROID_TEXT(region).parent)
