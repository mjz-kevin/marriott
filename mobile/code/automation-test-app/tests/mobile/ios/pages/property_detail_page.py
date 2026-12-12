from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class PropertyDetailPage(BasePages):
    FAVORITE_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "favoriteButton")
    SHARE_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "shareButton")
    DIRECTION_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "directionButton")
    CTA_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "HotelDetailFooterCTA")

    def is_in_page(self) -> bool:
        if self.is_element_displayed(
            self.CTA_BUTTON, timeout=20, name="hotel detail footer CTA"
        ):
            return True
        hotel_title = (
            AppiumBy.IOS_PREDICATE,
            'name == "hotelName" OR name == "tileHotelName"',
        )
        if self.is_element_displayed(hotel_title, timeout=10, name="hotel detail title"):
            return True
        return self.is_element_displayed(
            self.FAVORITE_BUTTON, timeout=5, name="favorite button"
        ) and self.is_element_displayed(
            self.SHARE_BUTTON, timeout=5, name="share button"
        )

    def is_in_page_by_name(self, name: str) -> bool:
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'(name == "hotelName" OR name == "tileHotelName") AND label == "{name}"',
        )
        if self.is_element_displayed(locator, timeout=10, name="hotel name by label"):
            return True
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{name}" OR name == "{name}"',
        )
        return self.is_element_displayed(locator, timeout=10, name="hotel name fallback")

    def go_to_rate_list_page(self):
        assert self.click(self.CTA_BUTTON, name="go to rate list page")
