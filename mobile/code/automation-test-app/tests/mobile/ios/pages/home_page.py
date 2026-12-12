import time
from appium.webdriver.common.appiumby import AppiumBy
from selenium.common.exceptions import (
    StaleElementReferenceException,
    NoSuchElementException,
)
from .base_pages import BasePages
from .guests_rooms_page import GuestsRoomsPage
from .special_rates_page import SpecialRatesPage
from .date_page import DatePage
from tests.utils.ai_locator_xpath import AILocatorXPATH


class HomePage(BasePages):
    CLOSE_BOTTOM_POP_UP_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "关闭" OR name == "关闭"',
    )
    FIND_HOTEL_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "查找酒店" OR name == "primaryButton"',
    )
    DISMISS_PUSH_OPT_IN_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'name == "Clear" OR label == "关闭"',
    )
    # Home shop transit: label shows selected city / stay dates (name stays location/date).
    LOCATION_BUTTON = (
        AppiumBy.XPATH,
        '//XCUIElementTypeButton[@name="location" or @label="上海"]',
    )
    DATE_BUTTON = (
        AppiumBy.XPATH,
        '//XCUIElementTypeButton[@name="date" or (contains(@label,"→") and contains(@label,"月"))]',
    )
    DATE_BUTTON_LOCATORS = (
        (AppiumBy.ACCESSIBILITY_ID, "date"),
        DATE_BUTTON,
        (
            AppiumBy.IOS_PREDICATE,
            'name == "date" OR (label CONTAINS "→" AND label CONTAINS "月")',
        ),
    )
    GUESTS_AND_ROOMS_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "guests")
    GUESTS_AND_ROOMS_LOCATORS = (
        GUESTS_AND_ROOMS_BUTTON,
        (
            AppiumBy.XPATH,
            '//XCUIElementTypeButton[@name="guests" or contains(@label,"客房") '
            'or contains(@label,"房间") or contains(@label,"宾客")]',
        ),
        (
            AppiumBy.IOS_PREDICATE,
            'name == "guests" OR label CONTAINS "客房" OR label CONTAINS "房间"',
        ),
    )
    SPECIAL_RATES_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "specialRates")
    SPECIAL_RATES_LOCATORS = (
        SPECIAL_RATES_BUTTON,
        (
            AppiumBy.XPATH,
            '//XCUIElementTypeButton[@name="specialRates" or contains(@label,"优惠") '
            'or contains(@label,"特别") or contains(@label,"房价")]',
        ),
        (
            AppiumBy.IOS_PREDICATE,
            'name == "specialRates" OR label CONTAINS "优惠" OR label CONTAINS "特别"',
        ),
    )
    TIER_TEXT = (AppiumBy.ACCESSIBILITY_ID, "tierText")
    LOYALTY_ICON = (AppiumBy.ACCESSIBILITY_ID, "loyaltyIcon")

    def __init__(self, driver):
        super().__init__(driver)
        self.ai_locator = AILocatorXPATH()

    def close_bottom_pop_up_if_displayed_within_time(self, wait_time=10):
        start_time = time.time()
        closed_count = 0
        while time.time() - start_time < wait_time:
            try:
                element = self.driver.find_element(*self.CLOSE_BOTTOM_POP_UP_BUTTON)
                element.click()
                closed_count += 1
                if closed_count >= 2:
                    break
            except (StaleElementReferenceException, NoSuchElementException):
                pass
            except Exception:
                pass

    def is_in_page(self):
        return self.is_element_displayed(
            self.FIND_HOTEL_BUTTON, timeout=15, name="check Find Hotel Button"
        )

    def is_shop_hotel_transit_ui_displayed(self):
        checks = [
            (self.LOCATION_BUTTON, "location selector"),
            (self.DATE_BUTTON, "date selector"),
            (self.FIND_HOTEL_BUTTON, "find hotel button"),
        ]
        return all(
            self.is_element_displayed(locator, timeout=10, name=label)
            for locator, label in checks
        )

    def is_silver_elite_tier_displayed(self):
        return self.is_element_displayed(
            self.TIER_TEXT, timeout=10, name="silver tier text"
        ) and self.is_element_displayed(
            self.LOYALTY_ICON, timeout=10, name="loyalty icon"
        )

    def click_location(self):
        locators = (
            self.LOCATION_BUTTON,
            (AppiumBy.ACCESSIBILITY_ID, "location"),
            (
                AppiumBy.IOS_PREDICATE,
                'name == "location" OR label CONTAINS "上海"',
            ),
        )
        assert self.click_any(locators, name="click location selector"), (
            "Could not open location picker"
        )

    def select_special_rates(self, rate_names: list[str]):
        assert self.click_any(
            self.SPECIAL_RATES_LOCATORS, name="click special rates selector"
        ), (
            "Could not open special rates selector"
        )
        special_rates_page = SpecialRatesPage(self.driver)
        assert special_rates_page.is_in_page(), "Special rates sheet is not displayed"
        special_rates_page.select_rates(rate_names)
        special_rates_page.apply()

    def set_number_of_rooms(self, room_count: int):
        assert self.click_any(
            self.GUESTS_AND_ROOMS_LOCATORS, name="click guests and rooms selector"
        ), (
            "Could not open guests and rooms selector"
        )
        GuestsRoomsPage(self.driver).set_room_count(room_count)

    def click_find_hotel_button(self):
        if self.is_element_displayed(
            self.DISMISS_PUSH_OPT_IN_BUTTON,
            timeout=3,
            name="check push opt-in dismiss",
        ):
            self.click(self.DISMISS_PUSH_OPT_IN_BUTTON, name="dismiss push opt-in")
        self.click(self.FIND_HOTEL_BUTTON, name="click Find Hotel Button")

    def open_date_picker(self):
        assert self.click_any(self.DATE_BUTTON_LOCATORS, name="click date selector"), (
            "Could not open date selector"
        )

    def enable_flexible_dates_search(self):
        self.open_date_picker()
        date_page = DatePage(self.driver)
        assert date_page.is_in_page(), "Date picker is not displayed"
        date_page.enable_flexible_dates()
        date_page.apply()

    def select_specific_search_dates(self, start_offset_days: int, nights: int = 1):
        self.open_date_picker()
        date_page = DatePage(self.driver)
        assert date_page.is_in_page(), "Date picker is not displayed"
        date_page.select_stay_starting_in_days(start_offset_days, nights=nights)
        date_page.apply()
