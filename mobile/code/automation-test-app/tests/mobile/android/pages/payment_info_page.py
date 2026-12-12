from typing import Optional
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class PaymentInfoPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR.ANDROID_ID('backButton')
    ADD_CARD_BUTTON = LOCATOR.ANDROID_ID('addCreditCardButton')
    CARD_ITEM_TEXT = LOCATOR.XPATH('//android.widget.TextView[@resource-id="cardNumber"]/..')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '信用卡'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.ADD_CARD_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def back(self):
        self._click(self.BACK_BUTTON)

    def go_to_add_page(self):
        assert self._click(self.ADD_CARD_BUTTON)

    def go_to_edit_page(self, idx: Optional[int] = None, card_number_last_4: Optional[str] = None):
        elements = self._find_elements(self.CARD_ITEM_TEXT)
        assert elements, 'No cards found'
        assert idx or card_number_last_4
        if idx:
            assert 1 <= idx <= len(elements)
            elements[idx - 1].click()
        elif card_number_last_4:
            assert len(card_number_last_4) == 4
            for element in elements:
                content = element.find_element('/android.widget.TextView[@resource-id="cardNumber"]').text
                if card_number_last_4 in content:
                    element.click()

    def is_have_credit_card(self) -> bool:
        return self._wait_until_displayed(self.CARD_ITEM_TEXT, timeout=5)
