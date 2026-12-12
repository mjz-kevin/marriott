import time

from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class RateListPage(BasePages):
    PROPERTY_DETAIL_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "酒店详情" OR name == "酒店详情"',
    )
    USE_POINT_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "使用积分" OR name == "使用积分"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(
            self.PROPERTY_DETAIL_BUTTON, name="property detail button"
        )

    def is_in_page_by_name(self, name: str) -> bool:
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{name}" OR name == "{name}"',
        )
        return self.is_element_displayed(locator, name=f"property name {name}")

    def select_rate(self, room_name, rate_name="会员房价 灵活退改，"):
        room_locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{room_name}" OR name == "{room_name}"',
        )
        view_rates_locator = (
            AppiumBy.IOS_PREDICATE,
            'label == "查看价格" OR name == "查看价格"',
        )
        rate_locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{rate_name}" OR name == "{rate_name}"',
        )
        select_locator = (
            AppiumBy.IOS_PREDICATE,
            'label == "选择" OR name == "选择"',
        )

        assert self.swipe.swipe_to_element(room_locator, direction="up")
        assert self.click(view_rates_locator, name="view room rates")
        assert self.swipe.swipe_to_element(rate_locator, direction="up")
        assert self.click(select_locator, name="select rate")

    def enable_use_points(self):
        assert self.click(self.USE_POINT_BUTTON, name="enable use points")

    def select_points_rate(self, room_name, points_rate_name: str):
        self.enable_use_points()
        self.select_rate(room_name, points_rate_name)

    def select_cash_and_points_rate(self, room_name, rate_name: str):
        self.enable_use_points()
        self.select_rate(room_name, rate_name)

    def select_point_savers_rate(self, room_name, rate_name: str):
        self.enable_use_points()
        self.select_rate(room_name, rate_name)

    def select_rates_for_multi_room(self, room_name, rate_name, room_count: int):
        for index in range(room_count):
            self.select_rate(room_name, rate_name)
            time.sleep(2)
