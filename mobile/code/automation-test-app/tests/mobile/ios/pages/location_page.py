from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class LocationPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "目的地"',
    )
    SEARCH_FIELD = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeTextField[`visible == 1`]',
    )
    SEARCH_FIELD_FALLBACK = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeTextField[`visible == 1`]',
    )
    POPULAR_DESTINATIONS_HEADER = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "热门目的地" OR label CONTAINS "推荐目的地" OR name == "popularDestinationsTitle"',
    )
    SAMPLE_POPULAR_CITY = (
        AppiumBy.IOS_PREDICATE,
        'label == "上海" OR label == "北京" OR label == "三亚"',
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        if self.wait_until_displayed(self.TITLE, timeout=5):
            return True
        return self.is_element_displayed(
            self.SEARCH_FIELD,
            timeout=10,
            name="location picker search field",
        )

    def search_and_select_city(self, city: str):
        assert self.input_text(
            self.SEARCH_FIELD, city, name="location city search field"
        ), f"Failed to enter city {city} in location search"
        city_result = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{city}" OR name == "{city}" OR label CONTAINS "{city}"',
        )
        assert self.click(city_result, name=f"select city {city} from search results")

    def _has_search_field(self, timeout=10) -> bool:
        return self.is_element_displayed(
            self.SEARCH_FIELD, timeout=timeout, name="city search field"
        ) or self.is_element_displayed(
            self.SEARCH_FIELD_FALLBACK,
            timeout=timeout,
            name="city search text field",
        )

    def is_china_city_pick_list_displayed(self, timeout=10) -> bool:
        if not self.is_in_page() and not self._has_search_field(timeout=timeout):
            return False
        if not self._has_search_field(timeout=timeout):
            return False
        has_header = self.is_element_displayed(
            self.POPULAR_DESTINATIONS_HEADER,
            timeout=timeout,
            name="popular destinations header",
        )
        has_city = self.is_element_displayed(
            self.SAMPLE_POPULAR_CITY,
            timeout=timeout,
            name="popular city in pick list",
        )
        return has_header or has_city

    def switch_location_in_poplar_destinations(self, location: str):
        destination = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{location}" OR name == "{location}"',
        )
        assert self.click(
            destination, name=f"switch popular destination {location}"
        ), f"Popular destination {location} not found"
