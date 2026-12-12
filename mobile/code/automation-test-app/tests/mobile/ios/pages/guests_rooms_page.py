from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class GuestsRoomsPage(BasePages):
    TITLE = (AppiumBy.ACCESSIBILITY_ID, "bottomSheetTitle")
    INCREASE_ROOM_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'name == "increaseRoomCount" OR label == "增加" OR label == "+"',
    )
    APPLY_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "完成" OR name == "applyButton" OR label == "应用"',
    )

    def is_in_page(self) -> bool:
        return bool(self.wait_until_displayed(self.TITLE))

    def set_room_count(self, room_count: int):
        assert room_count >= 1, "room count must be at least 1"
        assert self.is_in_page(), "Guests and rooms sheet is not displayed"
        for _ in range(room_count - 1):
            assert self.click(
                self.INCREASE_ROOM_BUTTON, name="increase room count"
            )
        assert self.click(self.APPLY_BUTTON, name="apply guests and rooms")
