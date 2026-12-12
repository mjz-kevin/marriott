from typing import Literal
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AppBrowserPage(BasePages):
    """
    Base Chrome Browser
    """
    TITLE = LOCATOR.XPATH('//android.widget.TextView[ends-with(@resource-id,"title_bar")]')
    URL_VIEW = LOCATOR.XPATH('//android.widget.TextView[ends-with(@resource-id,"url_bar")]')
    BACK_BUTTON = LOCATOR(value='关闭标签页')
    MINIMIZE_BUTTON = LOCATOR(value='最小化标签页')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.URL_VIEW)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.MINIMIZE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_collected_personal_info_page(self) -> bool:
        try:
            assert self._get_text(self.TITLE) == '个人信息收集清单'
            assert self._get_text(self.URL_VIEW) == 'marriott.com.cn'
            assert self._display_by_ocr('目的')
            assert self._display_by_ocr('使用场景')
            assert self._display_by_ocr('ios')
            assert self._display_by_ocr('安卓')
            return True
        except AssertionError as e:
            logger.error(f'Not in Collect Personal Info Page [{self.page_name}]: {e}')
            return False
