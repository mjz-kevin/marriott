from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class ReservationViewDetailPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "预订详情" OR name == "reservationDetailsTitle"',
    )
    CANCEL_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "取消预订" OR name == "cancelReservationButton"',
    )
    CANCEL_ALERT_CONTINUE = (
        AppiumBy.IOS_PREDICATE,
        'label == "继续" OR name == "继续"',
    )
    ACCEPT_CANCELLATION_FEE = (
        AppiumBy.IOS_PREDICATE,
        'label == "接受" OR label CONTAINS "接受"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="reservation details title")

    def is_in_page_by_keys(self, *keys) -> bool:
        for key in keys:
            locator = (
                AppiumBy.IOS_PREDICATE,
                f'label == "{key}" OR name == "{key}"',
            )
            if not self.is_element_displayed(locator, name=f"reservation detail {key}"):
                return False
        return True

    def cancel_reservation(self):
        assert self.swipe.swipe_to_element(self.CANCEL_BUTTON, direction="up"), (
            "Cancel reservation button not found"
        )
        assert self.click(self.CANCEL_BUTTON, name="cancel reservation")
        if self.is_element_displayed(
            self.CANCEL_ALERT_CONTINUE, timeout=5, name="cancel alert continue"
        ):
            assert self.click(self.CANCEL_ALERT_CONTINUE, name="confirm cancel continue")
        if self.is_element_displayed(
            self.ACCEPT_CANCELLATION_FEE, timeout=10, name="accept cancellation fee"
        ):
            assert self.click(self.ACCEPT_CANCELLATION_FEE, name="accept cancellation fee")
