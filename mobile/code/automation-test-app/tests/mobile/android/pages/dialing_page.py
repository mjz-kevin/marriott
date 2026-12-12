from tests.mobile.common.locator import LOCATOR
from tests.utils.logger import logger
from ._base_pages import BasePages


class DialingPage(BasePages):
    CALL_BUTTON = LOCATOR(value='拨号')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.CALL_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False
