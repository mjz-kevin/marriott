from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class ReservationReviewPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "已为您准备就绪。" OR name == "已为您准备就绪。"',
    )
    DONE_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "完成" OR name == "完成"',
    )
    CONFIRMATION_NUMBER = (
        AppiumBy.IOS_PREDICATE,
        'name == "confirmationNumber" OR label MATCHES "^[0-9]+$"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="review page title")

    def is_in_page_by_keys(self, property_name: str, room_name: str) -> bool:
        property_locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{property_name}" OR name == "{property_name}"',
        )
        room_locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{room_name}" OR name == "{room_name}"',
        )
        return self.is_element_displayed(
            property_locator, name="review property"
        ) and self.is_element_displayed(room_locator, name="review room")

    def done(self):
        assert self.click(self.DONE_BUTTON, name="finish reservation review")

    def get_confirmation_number(self):
        element = self.wait_until_displayed(
            self.CONFIRMATION_NUMBER, name="confirmation number"
        )
        assert element, "Confirmation number not found"
        return element.text
