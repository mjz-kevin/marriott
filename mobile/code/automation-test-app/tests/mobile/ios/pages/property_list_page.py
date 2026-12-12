import time
from typing import Union

from appium.webdriver.common.appiumby import AppiumBy
from appium.webdriver.webelement import WebElement
from selenium.common.exceptions import (
    StaleElementReferenceException,
    NoSuchElementException,
)
from .base_pages import BasePages


class PropertyListPage(BasePages):
    FILTER_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "filterButton",
    )
    BRAND_UNAVAILABLE_MESSAGE = (
        AppiumBy.IOS_PREDICATE,
        'name == "brandUnavailableMessage" OR label CONTAINS "品牌" OR label CONTAINS "brand"',
    )
    RESULT_COUNT_TEXT = (
        AppiumBy.ACCESSIBILITY_ID,
        "resultCount",
    )
    PROPERTY_CARDS = (
        AppiumBy.XPATH,
        '//XCUIElementTypeOther[.//XCUIElementTypeStaticText[@name="tileHotelName"]]',
    )
    MAP_VIEW_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'name == "mapButton" OR name == "mapViewButton" OR label == "地图"',
    )
    LIST_VIEW_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'name == "listButton" OR name == "listViewButton" OR label == "列表"',
    )
    NO_POINTS_AVAILABILITY_HINT = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "暂无可兑" OR label CONTAINS "无积分" OR label CONTAINS "积分不足"',
    )

    def __init__(self, driver):
        super().__init__(driver)

    def open_filters(self):
        assert self.click(self.FILTER_BUTTON, name="open property list filters")

    def is_brand_unavailability_message_displayed(self, timeout=15) -> bool:
        return self.is_element_displayed(
            self.BRAND_UNAVAILABLE_MESSAGE,
            timeout=timeout,
            name="brand unavailability message",
        )

    def wait_for_page_load(self, timeout=30):
        ready_locators = (
            self.RESULT_COUNT_TEXT,
            self.FILTER_BUTTON,
            (
                AppiumBy.IOS_PREDICATE,
                'name == "tileHotelName"',
            ),
            (
                AppiumBy.XPATH,
                '//XCUIElementTypeStaticText[@name="tileHotelName"]',
            ),
        )
        deadline = time.time() + timeout
        while time.time() < deadline:
            for locator in ready_locators:
                if self.is_element_displayed(
                    locator, timeout=2, name="property list ready marker"
                ):
                    return True
            time.sleep(0.5)
        return False

    def get_property_name(self, index):
        try:
            property_cards = self.driver.find_elements(*self.PROPERTY_CARDS)
            if index < len(property_cards):
                return (
                    property_cards[index]
                    .find_element(
                        AppiumBy.XPATH,
                        './/XCUIElementTypeStaticText[@name="tileHotelName"]',
                    )
                    .text
                )
            print(f"Index {index} out of range for property cards")
            return None
        except Exception as e:
            print(f"Failed to get property name at index {index}: {e}")
            return None

    def get_property_state(self, index):
        try:
            property_cards = self.driver.find_elements(*self.PROPERTY_CARDS)
            if index < len(property_cards):
                temp = property_cards[index].find_elements(
                    AppiumBy.XPATH, ".//XCUIElementTypeStaticText"
                )
                for el in temp:
                    print(f"property card {index} text element: {el.text}")
                return temp[-1].text
            print(f"Index {index} out of range for property cards")
            return None
        except Exception as e:
            print(f"Failed to get property state at index {index}: {e}")
            return None

    def get_property_card_by_name(self, hotel_name: str):
        try:
            property_cards = self.driver.find_elements(*self.PROPERTY_CARDS)
            for card in property_cards:
                actual_name = card.find_element(
                    AppiumBy.XPATH,
                    './/XCUIElementTypeStaticText[@name="tileHotelName"]',
                ).text
                if actual_name == hotel_name:
                    return card
            return None
        except Exception as e:
            print(f"Failed to get property card by name {hotel_name}: {e}")
            return None

    def scroll_down_to_find_hotel(self, hotel_name) -> Union[None, WebElement]:
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'name == "{hotel_name}" OR label == "{hotel_name}"',
        )
        element = self.swipe.swipe_to_element(locator, direction="up")
        assert element, f"No hotel found with name {hotel_name}"
        return element

    def click_hotel_name(self, hotel_name):
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'name == "{hotel_name}" OR label == "{hotel_name}"',
        )
        assert self.click(locator, name=f"click hotel {hotel_name}")

    def switch_to_map_view(self):
        assert self.click(self.MAP_VIEW_BUTTON, name="switch to map view")

    def is_first_property_card_visible(self, timeout=15) -> bool:
        hotel_name = self.get_property_name(0)
        if not hotel_name:
            return False
        return self.is_element_displayed(
            (
                AppiumBy.IOS_PREDICATE,
                f'name == "{hotel_name}" OR label == "{hotel_name}"',
            ),
            timeout=timeout,
            name="first property card on map",
        )

    def is_points_rate_displayed_on_first_card(self, timeout=10) -> bool:
        try:
            property_cards = self.driver.find_elements(*self.PROPERTY_CARDS)
            if not property_cards:
                return False
            texts = [
                el.text
                for el in property_cards[0].find_elements(
                    AppiumBy.XPATH, ".//XCUIElementTypeStaticText"
                )
            ]
            return any("积分" in text for text in texts)
        except Exception as e:
            print(f"Failed to read points rate on first card: {e}")
            return False

    def is_no_points_availability_on_first_card(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.NO_POINTS_AVAILABILITY_HINT,
            timeout=timeout,
            name="no points availability hint",
        ):
            return True
        try:
            property_cards = self.driver.find_elements(*self.PROPERTY_CARDS)
            if not property_cards:
                return False
            texts = [
                el.text
                for el in property_cards[0].find_elements(
                    AppiumBy.XPATH, ".//XCUIElementTypeStaticText"
                )
            ]
            return any(
                marker in text
                for text in texts
                for marker in ("暂无可兑", "无积分", "积分不足", "不可兑")
            )
        except Exception as e:
            print(f"Failed to read no-points state on first card: {e}")
            return False
