from typing import Optional
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class ReservationPaymentInfoPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR.ANDROID_ID('backButton')
    ADD_CARD_BUTTON = LOCATOR.ANDROID_TEXT('添加另一张卡')
    SAVE_BUTTON = LOCATOR.ANDROID_TEXT('保存')
    CARD_ITEM_TEXT = LOCATOR.XPATH('//android.widget.Button[@text="编辑"]/..')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '选择一张银行卡'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.ADD_CARD_BUTTON)
            assert self._wait_until_displayed(self.SAVE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_add_page(self):
        assert self._click(self.ADD_CARD_BUTTON)

    def go_to_edit_page(self, idx: Optional[int] = None, card_number_last_4: Optional[str] = None):
        elements = self._find_elements(self.CARD_ITEM_TEXT)
        assert elements, 'No cards found'
        assert idx or card_number_last_4
        if idx:
            assert 1 <= idx <= len(elements)
            elements[idx].click()
        elif card_number_last_4:
            assert len(card_number_last_4) == 4
            for _idx in range(len(elements)):
                cur_card_locator = self.CARD_ITEM_TEXT.index(_idx + 1)
                card_number_locator = cur_card_locator.join(
                    '/android.widget.TextView[starts-with(@text,"••••")]')
                content = self._get_text(card_number_locator)
                if card_number_last_4 in content:
                    edit_button_locator = cur_card_locator.join(
                        '/android.widget.Button[@text="编辑"]')
                    self._click(edit_button_locator)
                    return
            raise AssertionError('No cards found')

    def done(self):
        assert self._click(self.SAVE_BUTTON)
