import time
from typing import Optional, Literal
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class PaymentInfoAddCreditCardPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="添加银行卡"]',
    )
    BACK_BUTTON = LOCATOR(value='返回')
    DONE_BUTTON = LOCATOR.XPATH(
        '//*[@resource-id="doneButton"]'
    )
    CREDIT_CAR_NUMBER_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="creditCardNumberField"]//android.widget.EditText'
    )
    CARD_TYPE_SELECTOR = LOCATOR.XPATH(
        '//*[@resource-id="cardTypeField"]//android.widget.EditText'
    )
    CARD_EXP_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="cardExpField"]//android.widget.EditText'
    )
    CARD_HOLDER_NAME_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="cardHolderNameField"]//android.widget.EditText'
    )
    CVV_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="cvvField"]//android.widget.EditText'
    )
    ZIP_CODE_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="zipCodeField"]//android.widget.EditText'
    )
    PURPOSE_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="purposeField"]'
    )
    CARD_NICKNAME_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="nickNameField"]//android.widget.EditText'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.DONE_BUTTON)
            assert self._wait_until_displayed(self.CREDIT_CAR_NUMBER_INPUT)
            # assert self._wait_until_displayed(self.CARD_TYPE_SELECTOR)
            assert self._wait_until_displayed(self.CARD_EXP_INPUT)
            # assert self._wait_until_displayed(self.CARD_HOLDER_NAME_INPUT)
            # assert self._wait_until_displayed(self.CVV_INPUT)
            # assert self._wait_until_displayed(self.ZIP_CODE_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def input_fields(
            self, *,
            number, expire,
            holder=None,
            cvv=None,
            card_type='auto',
            zip_code=None,
            purpose: Literal[None, '商务', '个人', '其它'] = None,
            card_nickname=None,
    ):
        if not self._wait_until_displayed(self.CREDIT_CAR_NUMBER_INPUT, timeout=5):
            self.swipe.swipe_down()
        self._input_text(self.CREDIT_CAR_NUMBER_INPUT, number)
        if card_type != 'auto':
            # todo
            pass
        self._input_text(self.CARD_EXP_INPUT, expire)
        if holder:
            self._input_text(self.CARD_HOLDER_NAME_INPUT, holder)
        if cvv:
            self._input_text(self.CVV_INPUT, cvv)
        if zip_code:
            self._input_text(self.ZIP_CODE_INPUT, zip_code)
        if purpose:
            assert self.swipe.swipe_to_element(self.PURPOSE_INPUT, max_swipes=1)
            assert self._click(self.PURPOSE_INPUT, timeout=3)
            time.sleep(1)
            assert self._click(self.locator.text(purpose))
            time.sleep(1)
        if card_nickname:
            assert self.swipe.swipe_to_element(self.CARD_NICKNAME_INPUT, max_swipes=1)
            self._input_text(self.CARD_NICKNAME_INPUT, card_nickname)
        assert self._click(self.DONE_BUTTON)
