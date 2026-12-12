from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class ReservationViewPage(BasePages):
    BACK_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "返回")
    DIRECTION_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "获取路线")
    CALL_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "致电")
    PHONE_DIALER = (
        AppiumBy.IOS_PREDICATE,
        'name == "电话" OR name == "MobilePhone" OR label == "呼叫" OR label == "Call"',
    )
    MAPS_APP = (
        AppiumBy.IOS_PREDICATE,
        'name == "地图" OR name == "Maps"',
    )
    MODIFY_OR_CANCEL_ENTRY = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "修改或取消" OR label == "修改或取消预订"',
    )
    CANCEL_SOME_ROOMS_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "取消部分客房" OR label CONTAINS "取消部分"',
    )
    CANCEL_SOME_ROOMS_WEBVIEW = (
        AppiumBy.IOS_PREDICATE,
        'name CONTAINS "marriott" OR label CONTAINS "marriott" OR name == "WebView"',
    )
    MODIFY_RESERVATION_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "修改预订" OR name == "modifyReservationButton"',
    )
    MODIFY_OR_CANCEL_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "修改或取消" OR label CONTAINS "修改预订"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.BACK_BUTTON, name="reservation view back")

    def is_in_page_by_keys(self, property_name: str) -> bool:
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{property_name}" OR name == "{property_name}"',
        )
        return self.is_element_displayed(locator, name="reservation view property name")

    def cancel_some_rooms(self):
        if not self.is_element_displayed(
            self.CANCEL_SOME_ROOMS_BUTTON, timeout=3, name="cancel some rooms"
        ):
            self.open_modify_or_cancel_details()
        assert self.swipe.swipe_to_element(
            self.CANCEL_SOME_ROOMS_BUTTON, direction="up"
        ), "Cancel some rooms option not found"
        assert self.click(self.CANCEL_SOME_ROOMS_BUTTON, name="cancel some rooms")

    def is_cancel_some_rooms_webview_displayed(self, timeout=15) -> bool:
        return self.is_element_displayed(
            self.CANCEL_SOME_ROOMS_WEBVIEW,
            timeout=timeout,
            name="cancel some rooms web view",
        )

    def open_modify_or_cancel_details(self):
        assert self.swipe.swipe_to_element(
            self.MODIFY_OR_CANCEL_ENTRY, direction="up"
        ), "Modify or cancel entry not found"
        assert self.click(self.MODIFY_OR_CANCEL_ENTRY, name="open reservation details")

    def is_modify_reservation_displayed(self, timeout=5) -> bool:
        return self.is_element_displayed(
            self.MODIFY_RESERVATION_BUTTON,
            timeout=timeout,
            name="modify reservation button",
        ) or self.is_element_displayed(
            self.MODIFY_OR_CANCEL_BUTTON,
            timeout=timeout,
            name="modify or cancel reservation",
        )

    def tap_call_hotel(self):
        assert self.click(self.CALL_BUTTON, name="call hotel from reservation view")

    def tap_get_directions(self):
        assert self.click(
            self.DIRECTION_BUTTON, name="get directions from reservation view"
        )

    def is_phone_dialer_displayed(self, timeout=15) -> bool:
        try:
            info = self.driver.execute_script("mobile: activeAppInfo")
            bundle_id = (info or {}).get("bundleId", "")
            if bundle_id in ("com.apple.mobilephone", "com.apple.MobilePhone"):
                return True
        except Exception:
            pass
        return self.is_element_displayed(
            self.PHONE_DIALER, timeout=timeout, name="phone dialer UI"
        )

    def is_maps_navigation_displayed(self, timeout=15) -> bool:
        try:
            info = self.driver.execute_script("mobile: activeAppInfo")
            bundle_id = (info or {}).get("bundleId", "")
            if bundle_id == "com.apple.Maps":
                return True
        except Exception:
            pass
        return self.is_element_displayed(
            self.MAPS_APP, timeout=timeout, name="Apple Maps app"
        )
