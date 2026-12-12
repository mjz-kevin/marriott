from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class TripsPage(BasePages):
    TITLE = (AppiumBy.ACCESSIBILITY_ID, "旅程页头")
    CURRENT_TAB = (
        AppiumBy.IOS_PREDICATE,
        'label == "当前" OR name == "当前"',
    )
    CANCEL_TAB = (
        AppiumBy.IOS_PREDICATE,
        'label == "已取消" OR name == "已取消"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="trips page title")

    def is_find_reservation_on_current(self, confirm_number) -> bool:
        self.click(self.CURRENT_TAB, name="open current trips tab")
        locator = self.locator.text(f"确认编号：{confirm_number}")
        return bool(self.swipe.swipe_to_element(locator, direction="up"))

    def is_find_reservation_on_cancel(self, confirm_number) -> bool:
        self.click(self.CANCEL_TAB, name="open canceled trips tab")
        locator = self.locator.text(f"确认编号：{confirm_number}")
        return bool(self.swipe.swipe_to_element(locator, direction="up"))

    def switch_to_trips_tab(self):
        return self.switch_to_tab("trips")

    def select_reservation(self, confirm_number):
        locator = self.locator.text(f"确认编号：{confirm_number}")
        assert self.swipe.swipe_to_element(locator, direction="up"), (
            f"Reservation {confirm_number} not found on trips"
        )
        assert self.click(locator, name="select reservation from trips")
