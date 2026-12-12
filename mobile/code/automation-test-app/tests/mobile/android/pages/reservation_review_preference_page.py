import time
from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class ReservationReviewPreferencePage(BasePages):
    TITLE = LOCATOR.XPATH('//android.widget.TextView[@text="管理客房偏好"]')
    BACK_BUTTON = LOCATOR(value='返回')
    DONE_BUTTON = LOCATOR.ANDROID_TEXT('保存')
    FEATHER_FREE_ROOM_REQUEST_BUTTON = LOCATOR.ANDROID_ID('toggleSwitch')
    ACCESSIBILITY_BUTTON = LOCATOR.ANDROID_TEXT('无障碍设施')
    ROOM_LOCATION_BUTTON = LOCATOR.ANDROID_TEXT('客房位置')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.DONE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def select_feather_free_room(self):
        assert self._click(self.FEATHER_FREE_ROOM_REQUEST_BUTTON)
        assert self._click(self.DONE_BUTTON)
