from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class OfferDetailPage(BasePages):
    BACK_BUTTON = LOCATOR(value='返回')
    SHARE_BUTTON = LOCATOR(value='分享')
    TITLE = LOCATOR.XPATH('//*[ends-with(@resource-id,"offer_label_text_view")]')
    CTA_BUTTON = LOCATOR.XPATH('//*[ends-with(@resource-id,"offer_details_search_button")]')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SHARE_BUTTON)
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.CTA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False
