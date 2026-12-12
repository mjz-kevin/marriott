import time
from typing import List, Optional
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class RoomAndGuestPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//*[@resource-id="bottomSheetTitle"]'
    )
    DONE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="确定"]/following-sibling::android.widget.Button'
    )
    ROOM_DECREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="房间"]/following-sibling::android.view.View[1]'
    )
    ROOM_INCREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="房间"]/following-sibling::android.view.View[2]'
    )
    ROOM_COUNT_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="房间"]/following-sibling::android.widget.TextView[1]'
    )
    GUEST_DECREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="成人（每间客房）"]/following-sibling::android.view.View[1]'
    )
    GUEST_INCREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="成人（每间客房）"]/following-sibling::android.view.View[2]'
    )
    GUEST_COUNT_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="成人（每间客房）"]/following-sibling::android.widget.TextView[1]'
    )
    KID_DECREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="儿童（每间客房）"]/following-sibling::android.view.View[1]'
    )
    KID_INCREASE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="儿童（每间客房）"]/following-sibling::android.view.View[2]'
    )
    KID_COUNT_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="儿童（每间客房）"]/following-sibling::android.widget.TextView[1]'
    )
    WITH_PET_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="携带宠物出行"]'
    )
    WITH_PET_MORE_INFO_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="更多信息 [icon]" or @text="需收取费用。 [icon]"]'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '房间、宾客和宠物'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def select_room(self, count=1):
        assert count >= 1
        current_room_count = int(self._get_text(self.ROOM_COUNT_TEXT))
        if count > current_room_count:
            for _ in range(count - current_room_count):
                self._click(self.ROOM_INCREASE_BUTTON, name='Increase room count')
                time.sleep(1)
        elif count < current_room_count:
            for _ in range(current_room_count - count):
                self._click(self.ROOM_DECREASE_BUTTON, name='Decrease room count')
                time.sleep(1)
        self._click(self.DONE_BUTTON, name='Done button')

    def select_guest(self, count=1):
        assert count >= 1
        current_guest_count = int(self._get_text(self.GUEST_COUNT_TEXT))
        if count > current_guest_count:
            for _ in range(count - current_guest_count):
                self._click(self.GUEST_INCREASE_BUTTON, name='Increase guest count')
                time.sleep(1)
        elif count < current_guest_count:
            for _ in range(current_guest_count - count):
                self._click(self.GUEST_DECREASE_BUTTON, name='Decrease guest count')
                time.sleep(1)
        self._click(self.DONE_BUTTON, name='Done button')

    def select_kid(self, count=0, kid_ages: Optional[List[str]] = None):
        assert count >= 0
        kid_ages = kid_ages if kid_ages else []
        assert count == len(kid_ages)
        current_kid_count = int(self._get_text(self.KID_COUNT_TEXT))
        if count > current_kid_count:
            for _ in range(count - current_kid_count):
                self._click(self.GUEST_INCREASE_BUTTON, name='Increase kid count')
                time.sleep(1)
        elif count < current_kid_count:
            for _ in range(current_kid_count - count):
                self._click(self.GUEST_DECREASE_BUTTON, name='Decrease kid count')
                time.sleep(1)
        for _idx in range(count):
            locator = LOCATOR.XPATH(
                f'//*[@text="可能提供基于年龄的价格。"]/following-sibling::android.view.View[{_idx + 1}]'
            )
            self._click(locator)
            time.sleep(1)
            assert self._click(self.locator.text(kid_ages[_idx])), f'Do not found this text [{kid_ages[_idx]}]'
        self._click(self.DONE_BUTTON, name='Done button')

    def switch_with_pet(self, with_pet=True):
        current_pet_flag = self._get_text(self.WITH_PET_MORE_INFO_TEXT) == '需收取费用。 [icon]'
        if current_pet_flag != with_pet:
            self._click(self.WITH_PET_TEXT, name='click with pet')
            if with_pet:
                assert self._get_text(self.WITH_PET_MORE_INFO_TEXT) == '需收取费用。 [icon]'
            else:
                assert self._get_text(self.WITH_PET_MORE_INFO_TEXT) == '更多信息 [icon]'
        self._click(self.DONE_BUTTON, name='Done button')
