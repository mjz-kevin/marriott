import time
from typing import Union, Literal
from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class PropertyDetailPage(BasePages):
    HOTEL_NAME_TEXT = LOCATOR.ANDROID_ID('hotelName')
    FAVORITE_BUTTON = LOCATOR.ANDROID_ID('favoriteButton')
    SHARE_BUTTON = LOCATOR.ANDROID_ID('shareButton')
    BACK_BUTTON = LOCATOR.ANDROID_ID('backButton')
    CTA_BUTTON = LOCATOR.ANDROID_ID('HotelDetailFooterCTA')  # 选择客房
    DIRECTION_BUTTON = LOCATOR.ANDROID_ID('directionButton')
    PHONE_BUTTON = LOCATOR.ANDROID_ID('hotelPhoneNumber')
    MAP_VIEW = LOCATOR.ANDROID_ID('mapView')
    HOTEL_DES_TEXT = LOCATOR.ANDROID_ID('expandableText')
    PICTURE_VIEW_ALL_BUTTON = LOCATOR.ANDROID_ID('viewAllButton')
    HERO_VIEW = LOCATOR(
        AppiumBy.XPATH,
        '//android.view.View[@resource-id="hotelNameLogo"]/..'
    )
    EXPLORE_TEXT = LOCATOR.ANDROID_TEXT('探索')
    EXPLORE_DINING_TEXT = LOCATOR.ANDROID_TEXT('餐饮')
    EXPLORE_FITNESS_TEXT = LOCATOR.ANDROID_TEXT('健身')
    EXPLORE_SPA_TEXT = LOCATOR.ANDROID_TEXT('水疗')
    EXPLORE_ATTRACTIONS_TEXT = LOCATOR.ANDROID_TEXT('风景名胜')
    EXPLORE_PARK_TRANSIT_TEXT = LOCATOR.ANDROID_TEXT('停车与交通')
    EXPLORE_ACCESSIBILITY_TEXT = LOCATOR.ANDROID_TEXT('无障碍')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.FAVORITE_BUTTON)
            assert self._wait_until_displayed(self.SHARE_BUTTON)
            assert self._wait_until_displayed(self.DIRECTION_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_name(self, name: str) -> bool:
        try:
            assert self.get_property_name() == name, 'Preport Name Error'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_property_name(self):
        element = self._wait_until_displayed(self.HOTEL_NAME_TEXT)
        assert element
        return element.text

    def go_to_rate_list_page(self):
        assert self._click(self.CTA_BUTTON)

    def is_find_explore_item(
            self,
            name: Literal['餐饮', '健身', '水疗', '风景名胜', '停车与交通', '无障碍',]
    ) -> bool:
        if not self.swipe.swipe_to_element(self.EXPLORE_TEXT):
            self.swipe.swipe_to_element(self.EXPLORE_TEXT, direction='down')
        if self.swipe.swipe_to_element(self.locator.text(name), max_swipes=3):
            return True
        return False

    def click_explore_item(
            self,
            name: Literal['餐饮', '健身', '水疗', '风景名胜', '停车与交通', '无障碍',]
    ):
        """
        pre-condition: self.is_find_explore_item
        :param name:
        :return:
        """
        self._click(self.locator.text(name), name=f'Click Explore Item {name}')

    def is_in_explore_item_page(
            self,
            name: Literal['餐饮', '健身', '水疗', '风景名胜', '停车与交通', '无障碍',]
    ) -> bool:
        title_locator = LOCATOR.ANDROID_ID('pageTitle')
        assert self._wait_until_displayed(title_locator), f'Not found title in page {name}'
        if self._get_text(title_locator) == name:
            return True
        return False

    def check_explore_item_feature_detail_display(self, feature_name):
        feature_title_locator = LOCATOR(
            AppiumBy.XPATH,
            f'//android.widget.TextView[@resource-id="featureTitle" and @text="{feature_name}"]'
        )
        feature_sub_locator = LOCATOR.ANDROID_ID('featureSubTitle')
        assert self._wait_until_displayed(feature_title_locator)
        self._click(feature_title_locator)
        elements = self._find_elements(feature_sub_locator)
        assert elements, 'Not found feature sub in page'
        for ele in elements:
            assert ele.text
            assert len(ele.text) > 0
        self._click(feature_title_locator)

    def get_explore_item_feature_detail_image(self, feature_name):
        feature_title_locator = LOCATOR(
            AppiumBy.XPATH,
            f'//android.widget.TextView[@resource-id="featureTitle" and @text="{feature_name}"]'
        )
        assert self._wait_until_displayed(feature_title_locator)
        self._click(feature_title_locator)
        feature = self._wait_until_displayed(feature_title_locator.join('/../..'))
        assert feature is not None, f"Feature image {feature_name} not found"
        image = self.generate_image(element=feature)
        self._click(feature_title_locator)
        return image

    def is_wish_list_display(self):
        try:
            assert self._get_text(self.locator.id('bottomSheetTitle')) == '保存至', 'Title not found'
            assert self._wait_until_displayed(self.locator.id('saveButton')), 'Save btn not found'
            assert self._wait_until_displayed(self.locator.text('创建收藏清单')), 'Create btn not found'
            return True
        except AssertionError as e:
            logger.debug(e)
            return False

    def is_wish_list_display_by_guest(self):
        try:
            assert self._get_text(self.locator.id('bottomSheetTitle')) == '收藏该酒店', 'Title not found'
            assert self._wait_until_displayed(
                self.locator.text('登录或注册加入万豪旅享家，创建您的收藏清单，开始策划您的下次旅行。')), 'text not found'
            assert self._wait_until_displayed(self.locator.id('joinMarriottButton')), 'Join in button not found'
            assert self._wait_until_displayed(self.locator.id('signInButton')), 'login btn not found'
            return True
        except AssertionError as e:
            logger.debug(e)
            return False

    def save_wish_list(self):
        folder_name = f'Test-{self.faker_number()}'
        self._click(self.locator.text('创建收藏清单'))
        time.sleep(1)
        assert self._get_text(self.locator.id('bottomSheetTitle')) == '创建收藏清单', 'Title not found'
        assert self._wait_until_displayed(self.locator.text('收藏清单标题')), 'sub-title not found'
        self._input_text(self.locator.id('innerTextField'), folder_name)
        self._click(self.locator.id('saveButton'))
        assert self._wait_until_displayed(self.locator.text(f'保存至{folder_name}')), 'Not found create success totas'
        assert self._wait_until_displayed(self.locator.text('取消')), 'Not found cancel btn'
        assert self._wait_until_displayed(self.locator.text('更改')), 'Not found update btn'
        return folder_name
