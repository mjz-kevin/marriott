from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class SpecialCodePage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('bottomSheetTitle')
    CLOSE_BUTTON = LOCATOR.ANDROID_ID('close')
    CTA_BUTTON = LOCATOR.CLASS('android.widget.Button')
    ADD_INPUT = LOCATOR.ANDROID_ID('innerTextField')
    ADD_BUTTON = LOCATOR.ANDROID_TEXT('添加')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE), 'Not found Title'
            assert self._get_text(self.TITLE) == '特别房价', 'Title text is incorrect'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def add(self, *codes):
        for code in codes:
            checkbox_locator = self.locator.xpath(
                f'//android.widget.TextView[@text="{code}"]/following-sibling::android.widget.CheckBox'
            )
            if checkbox_ele := self._wait_until_displayed(checkbox_locator, timeout=3):
                if checkbox_ele.get_attribute('checked') == 'false':
                    checkbox_ele.click()
                continue

            self._input_text(self.ADD_INPUT, code)
            self._click(self.ADD_BUTTON)
            # assert self._wait_until_displayed(checkbox_locator), 'Not found code in checkbox list'
        self._click(self.CTA_BUTTON)
