import time
from typing import Dict, List
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR
from collections import defaultdict
from pypinyin import pinyin, Style


class LocationPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('bottomSheetTitle')
    MAP_BUTTON = LOCATOR.ANDROID_ID('mapLabel')
    CLOSE_BUTTON = LOCATOR.ANDROID_ID('close')
    SEARCH_INPUT = LOCATOR.ANDROID_ID('searchBarEditTextField')
    LOCATION_ICON = LOCATOR.ANDROID_ID('locationIcon')
    ALLOW_LOCATION_ACCESS_BUTTON = LOCATOR.ANDROID_ID('allowLocationAccessButton')
    RECENT_SEARCH_DELETE_BUTTON = LOCATOR.ANDROID_ID('recentSearchDeleteIcon')
    LOCATION_SUGGESTION_TEXT = LOCATOR.ANDROID_ID('locationSuggestion')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '目的地'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def _hide_keyboard(self):
        if self.action.is_keyboard_shown():
            logger.info('Hide keyboard shown')
            self.action.back()
            time.sleep(1)

    def switch_location_in_poplar_destinations(self, location):
        self._hide_keyboard()
        ele = LOCATOR.XPATH(f'//android.widget.TextView[@text="{location}"]')
        assert self._click(ele, name=f'Switch Poplar Destination {location}'), \
            f'Switch Poplar Destination {location} not found'

    def input_destination(self, destination):
        self._input_text(self.SEARCH_INPUT, destination)
        assert self._wait_until_displayed(self.LOCATION_SUGGESTION_TEXT)

    def select_destination_by_index(self, idx: int):
        assert 0 <= idx <= 3
        elements = self._find_elements(self.LOCATION_SUGGESTION_TEXT)
        assert elements, 'Not found any LOCATION_SUGGESTION_TEXT'
        elements[idx].click()

    def _city_pick_list_pre_locator(self, char):
        return LOCATOR.XPATH(f'//android.widget.ScrollView/android.widget.TextView[@text="{char}"]')

    def swipe_to_city_pick_list_dialog(self):
        self._hide_keyboard()
        assert self.swipe.swipe_to_element(self._city_pick_list_pre_locator('A')), 'Swipe to city pick location failed'

    def group_by_first_letter(self, *cities) -> Dict[str, List[str]]:
        result = defaultdict(list)
        for city in cities:
            if not city:
                continue
            # 获取首字拼音首字母，并转为大写
            py = pinyin(city[0], style=Style.FIRST_LETTER)
            first_letter = py[0][0].upper()
            result[first_letter].append(city)
        return dict(result)

    def check_city_pick_list_dialog(self, check_data=None):
        check_data = {
            'Z': ['枣庄', '张家界', '镇江', '珠海'],
            'D': ['大理', '大连', '大庆', '大同'],
        } if not check_data else check_data
        for letter, cities in check_data.items():
            self._click_by_ocr(letter, exact_match=True, min_x=800, min_y=900)
            for city in cities:
                assert self._wait_until_displayed(self.locator.text(city)), f'Not found city {city}'

    def check_city_not_in_city_pick_list(self, check_data=None):
        check_data = {
            'T': ['台湾'],
        } if not check_data else check_data
        for letter, cities in check_data.items():
            self._click_by_ocr(letter, exact_match=True, min_x=800, min_y=900)
            # self._click(self._city_pick_list_pre_locator(letter))
            for city in cities:
                assert not self._wait_until_displayed(self.locator.text(city), timeout=3), f'City is appear {city}'
