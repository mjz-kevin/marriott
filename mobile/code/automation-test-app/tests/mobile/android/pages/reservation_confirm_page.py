from typing import Literal, Dict
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class ReservationConfirmPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="已为您准备就绪。"]',
    )
    DONE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="完成"]/following-sibling::android.widget.Button'
    )
    SHARE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="分享"]/following-sibling::android.widget.Button'
    )
    FAVORITE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="保存" or @text="已收藏酒店"]/following-sibling::android.widget.Button'
    )
    CALENDER_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="添加至日历"]/following-sibling::android.widget.Button'
    )
    CONFIRMATION_NUMBER = LOCATOR.XPATH(
        r'//android.widget.TextView[@text="确认编号"]/following-sibling::android.widget.TextView[matches(@text, "^\d+$")]'
    )
    CHECK_IN_TITLE = LOCATOR.XPATH(
        '//*[@text="登记入住" and ends-with(@resource-id,"collapsable_header_large_text_view")]'
    )
    COST_TOTAL_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="住宿总数"]/following-sibling::android.widget.TextView[1]'
    )
    PREFERENCE_TITLE_TEXT = LOCATOR.ANDROID_TEXT('客房偏好与无障碍设施')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE), 'Title not found'
            assert self._wait_until_displayed(self.SHARE_BUTTON), 'Share button not found'
            assert self._wait_until_displayed(self.FAVORITE_BUTTON), 'Favorite button not found'
            assert self._wait_until_displayed(self.CALENDER_BUTTON), 'Calender button not found'
            assert self._wait_until_displayed(self.DONE_BUTTON), 'Done button not found'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_keys(self, property_name: str, room_name) -> bool:
        property_name_locator = LOCATOR.XPATH(f'//android.widget.TextView[@text="{property_name}"]')
        room_name_locator = LOCATOR.XPATH(f'//android.widget.TextView[@text="{room_name}"]')
        try:
            assert self._wait_until_displayed(property_name_locator)
            assert self._wait_until_displayed(room_name_locator)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def done(self):
        assert self._click(self.DONE_BUTTON, name='Cline Done Button')

    def get_confirmation_number(self):
        number = self._get_text(self.CONFIRMATION_NUMBER, name='Get Confirmation Number')
        assert number, 'Confirmation Number not found'
        return number

    def skip_check_in(self):
        if self._wait_until_displayed(self.CHECK_IN_TITLE, 10):
            assert self._click(self.locator.acc_id('返回'))

    def check_in(self):
        assert self._wait_until_displayed(self.CHECK_IN_TITLE)
        ...

    def get_total_cost(self, mode: Literal['cash', 'point', 'cash+point'] = 'cash') -> Dict[str, float]:
        if not self.swipe.swipe_to_element(self.COST_TOTAL_TEXT):
            if not self.swipe.swipe_to_element(self.COST_TOTAL_TEXT, direction='down'):
                raise AssertionError('Not found total cost')
        _text = self._get_text(self.COST_TOTAL_TEXT)
        if mode == 'cash+point':
            _text_list = _text.split('\n')
            return {
                'point': self._cost_to_float(_text_list[0]),
                'cash': self._cost_to_float(_text_list[1]),
            }
        return {mode: self._cost_to_float(_text)}

    def check_preference(self, *items):
        assert self.swipe.swipe_to_element(self.PREFERENCE_TITLE_TEXT)
        self.swipe.swipe_up()
        page_source = self.driver.page_source
        assert '不保证' in page_source
        for item in items:
            assert item in page_source
