from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class ReservationViewPage(BasePages):
    BACK_BUTTON = LOCATOR(value='返回')
    MESSAGE_BUTTON = LOCATOR(value='提醒')
    QUICK_ACTION_CAROUSEL = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_experience_quick_action_carousel")]'
    )
    DIRECTION_BUTTON = LOCATOR(value='获取路线')
    CALL_BUTTON = LOCATOR(value='致电')
    FAVORITE_BUTTON = LOCATOR(value='添加到收藏清单')
    FAVORITE_BUTTON2 = LOCATOR(value='从收藏清单中移除')
    SHARE_BUTTON = LOCATOR(value='分享', )
    MODIFY_BUTTON = LOCATOR(value='修改预订', )
    CALENDER_BUTTON = LOCATOR(value='添加至日历', )
    UPDATE_AND_CANCEL_BUTTON = LOCATOR(value=' 修改或取消预订     ', )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            self.deal_with_popup()
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.MESSAGE_BUTTON)
            assert self._wait_until_displayed(self.DIRECTION_BUTTON)
            assert self._wait_until_displayed(self.CALL_BUTTON)
            assert (self._wait_until_displayed(self.FAVORITE_BUTTON, timeout=5) or
                    self._wait_until_displayed(self.FAVORITE_BUTTON2, timeout=5))
            assert self._wait_until_displayed(self.SHARE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_keys(self, property_name: str) -> bool:
        property_name_locator = LOCATOR.XPATH(f'//android.widget.TextView[@text="{property_name}"]')
        try:
            assert self._wait_until_displayed(property_name_locator)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def check_quick_action(self, action_locator) -> bool:
        assert self.swipe.swipe_to_element(self.QUICK_ACTION_CAROUSEL, direction='down')
        for direction in ['left', 'left', 'right', 'right', None]:
            if self._wait_until_displayed(action_locator, timeout=3):
                return True
            if not direction:
                return False
            self.swipe.swipe_in_element(self.QUICK_ACTION_CAROUSEL, direction=direction)
        return False

    def deal_with_popup(self):
        card_locator = LOCATOR.CLASS('androidx.cardview.widget.CardView')
        if self._wait_until_displayed(card_locator, 5):
            self._click(self.locator.acc_id('关闭'), timeout=5, retries=0)

    def to_update(self):
        ...

    def to_detail(self):
        assert self.swipe.swipe_to_element(self.UPDATE_AND_CANCEL_BUTTON)
        assert self._click(self.UPDATE_AND_CANCEL_BUTTON)

    def click_call(self):
        if not self._wait_until_displayed(self.CALL_BUTTON, timeout=5):
            self.swipe.swipe_down()
        self._click(self.CALL_BUTTON, name='Call icon')

    def click_direction(self):
        assert self._wait_until_displayed(self.DIRECTION_BUTTON, timeout=5)
        self._click(self.DIRECTION_BUTTON, name='direction icon')
