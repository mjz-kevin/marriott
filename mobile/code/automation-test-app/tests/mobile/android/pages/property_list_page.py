import time
from typing import Union
from appium.webdriver.common.appiumby import AppiumBy
from selenium.common.exceptions import (
    StaleElementReferenceException,
)
from ._base_pages import BasePages
from appium.webdriver.webelement import WebElement
from tests.utils.logger import logger
from tests.mobile.common.locator import LOCATOR


class PropertyListPage(BasePages):
    RESULT_COUNT_TEXT = LOCATOR.ANDROID_ID('resultCount')
    PROPERTY_CARDS = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="tileHotelName"]/../..',
    )
    SEARCH_LOCATION_TEXT = LOCATOR.ANDROID_ID('searchLocation')
    BACK_BUTTON = LOCATOR.ANDROID_ID('backButton')
    FILTER_BUTTON = LOCATOR.XPATH(
        '//android.view.View[@resource-id="backButton"]/following-sibling::android.view.View[2]'
    )
    MAP_BUTTON = LOCATOR.ANDROID_TEXT('地图')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self):
        try:
            self._wait_until_displayed(self.RESULT_COUNT_TEXT, name="wait for property list page load", )
            return True
        except Exception as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_property_name(self, index):
        if (ele := self.get_property_card(index)) is None:
            logger.error(f"❌ Failed to get property name at index {index}")
            return None
        try:
            text = ele.find_element(
                AppiumBy.XPATH,
                ".//android.widget.TextView[@resource-id='tileHotelName']",
            ).text
            return text
        except Exception as e:
            logger.error(f"❌ Failed to get property name at index {index}: {e}")
            return None

    def get_property_card(self, index):
        try:
            property_cards = self._find_elements(self.PROPERTY_CARDS)
            if index < len(property_cards):
                return property_cards[index]
            else:
                logger.error(f"⚠️ Index {index} out of range for property cards")
                return None
        except Exception as e:
            logger.error(f"❌ Failed to get property card at index {index}: {e}")
            return None

    def get_property_card_by_name(self, hotel_name: str):
        try:
            property_cards = self._find_elements(self.PROPERTY_CARDS)
            for card in property_cards:
                actual_name = card.find_element(
                    AppiumBy.XPATH,
                    ".//android.widget.TextView[@resource-id='tileHotelName']",
                ).text
                if actual_name == hotel_name:
                    return card
            return None
        except Exception as e:
            logger.error(f"❌ Failed to get property card at name {hotel_name}: {e}")
            return None

    def get_property_card_image_by_name(self, hotel_name: str):
        card = self.get_property_card_by_name(hotel_name)
        assert card is not None, f"Property card {hotel_name} not found"
        return self.generate_image(element=card)

    def scroll_down_to_find_hotel(self, hotel_name) -> Union[None, WebElement]:
        """
        find hotel
        Args:
            hotel_name:

        Returns:
            False : Can not find hotel
            WebElement :
        """
        locator = (AppiumBy.XPATH, f'//*[@text="{hotel_name}" and @resource-id="tileHotelName"]')
        element = self.swipe.swipe_to_element(locator, direction="up")
        assert element, f'No hotel found with name {hotel_name}'
        return element

    def click_hotel_name(self, hotel_name=None):
        """
        if hotel_name is None : click first hotel name
        :param hotel_name:
        :return:
        """
        if hotel_name:
            locator = LOCATOR(AppiumBy.XPATH, f'//*[@text="{hotel_name}" and @resource-id="tileHotelName"]')
        else:
            locator = LOCATOR(AppiumBy.XPATH, f'(//*[@resource-id="tileHotelName"])[1]')
            hotel_name = self._get_text(locator)
        assert self._click(locator, name=f'Click hotel {hotel_name} to join detail page')

    def check_have_cash_and_point(self):
        """
        pre-condition:Use Point
        获取房间列表，直到发现包含cash和point都存在
        :return:
        """
        locator = LOCATOR.XPATH(
            '//android.widget.TextView[@resource-id="tileCurrencyLabel"]'
        )
        assert self._wait_until_displayed(locator), 'No property found'

        collected_texts = set()
        max_swipes = 20
        for _ in range(max_swipes):
            for el in self._find_elements(locator):
                try:
                    if el.is_displayed() and el.text:
                        logger.debug(f'Find tileCurrencyLabel {el.text}')
                        collected_texts.add(el.text)
                except StaleElementReferenceException:
                    continue

            if 'CNY/晚' in collected_texts and '积分/住宿' in collected_texts:
                logger.info(f'Hotel rate mode f[{collected_texts}]')
                return
            self.swipe.swipe_up()
            time.sleep(1)
        raise AssertionError('Can not find point and cash hotels')

    def check_no_available_room_display(self):
        assert self.locator.text('没有空房'), 'No found text "没有空房" '
        assert self.locator.text('您选择的日期范围内没有可用客房。'), 'No found text "您选择的日期范围内没有可用客房。" '
        assert self.locator.text('选择新日期。'), 'No found text "选择新日期。" '

    def check_unavailable_brand_display(self):
        assert self.locator.text('所选品牌不可用。'), 'No found text "所选品牌不可用。" '

    def go_to_filter_page(self):
        self._click(self.FILTER_BUTTON, name='click filter button')

    def go_to_map_view_by_button(self):
        assert self.swipe.swipe_to_element(self.FILTER_BUTTON, max_swipes=5)
        assert self._click(self.MAP_BUTTON, name='click map view button')

    def go_to_map_view_by_scroll_down(self):
        self.swipe.swipe_from_element(self.RESULT_COUNT_TEXT, direction='down')

    def is_in_map_view(self):
        try:
            assert not self._wait_until_displayed(self.PROPERTY_CARDS, timeout=5)
            assert self._wait_until_displayed(self.RESULT_COUNT_TEXT, timeout=5)
            return True
        except AssertionError as e:
            logger.debug(e)
            return False

    def is_property_in_map_view(self, property_name):
        try:
            assert self._wait_until_displayed(LOCATOR(value='保存到收藏清单'), timeout=5)
            assert self._wait_until_displayed(self.locator.text(property_name), timeout=5)
            return True
        except AssertionError as e:
            logger.debug(e)
            return False

    def is_special_code_display(self):
        try:
            assert self._wait_until_displayed(self.locator.id('tileAvailableOfferLabel'))
            return True
        except AssertionError as e:
            logger.debug(e)
            return False
