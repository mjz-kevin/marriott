import time
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class PaymentInfoEditCreditCardPage(BasePages):
    TITLE = LOCATOR.ANDROID_TEXT('编辑银行卡')
    BACK_BUTTON = LOCATOR(value='返回')
    DONE_BUTTON = LOCATOR.ANDROID_ID('doneButton')
    REMOVE_BUTTON = LOCATOR.ANDROID_ID('removeCardButton')
    CREDIT_CAR_NUMBER_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="creditCardNumberField"]//android.widget.EditText'
    )
    CARD_TYPE_SELECTOR = LOCATOR.XPATH(
        '//*[@resource-id="cardTypeField"]//android.widget.EditText'
    )
    CARD_EXP_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="cardExpField"]//android.widget.EditText'
    )
    ZIP_CODE_INPUT = LOCATOR.XPATH(
        '//*[@resource-id="zipCodeField"]//android.widget.EditText'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.DONE_BUTTON)
            assert self._wait_until_displayed(self.CREDIT_CAR_NUMBER_INPUT)
            assert self._wait_until_displayed(self.CARD_TYPE_SELECTOR)
            assert self._wait_until_displayed(self.CARD_EXP_INPUT)
            assert self._wait_until_displayed(self.ZIP_CODE_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def input_fields(
            self, *,
            number, expire,
            card_type='auto',
            zip_code=None
    ):
        if not self._wait_until_displayed(self.CREDIT_CAR_NUMBER_INPUT, timeout=5):
            self.swipe.swipe_down()
        self._input_text(self.CREDIT_CAR_NUMBER_INPUT, number)
        time.sleep(1)
        if card_type != 'auto':
            # todo
            pass
        self._clear(self.CARD_TYPE_SELECTOR)
        time.sleep(1)
        self._input_text(self.CARD_EXP_INPUT, expire)
        time.sleep(1)
        if zip_code:
            self._input_text(self.ZIP_CODE_INPUT, zip_code)
            time.sleep(1)
        assert self._click(self.DONE_BUTTON)

    def remove_card(self):
        self.swipe.swipe_to_element(self.REMOVE_BUTTON)
        self._click(self.REMOVE_BUTTON)
        assert self._click(self.locator.xpath('//android.widget.Button[@text="删除"]'))
        time.sleep(5)
