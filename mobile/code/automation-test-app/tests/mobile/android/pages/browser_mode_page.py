from typing import Literal
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class BrowserModePage(BasePages):
    SEARCH_INPUT = LOCATOR.ANDROID_TEXT('下次想去哪儿？')
    LOGIN_BUTTON = LOCATOR.XPATH('//android.widget.Button[@text="登录"]')
    SIGNIN_BUTTON = LOCATOR.XPATH('//android.widget.Button[@text="免费加入"]')
    ACTION_CARD_VIEWS = LOCATOR.XPATH('//*[ends-with(@resource-id,"quick_action_card_view")]')
    BRAND_CARD_VIEWS = LOCATOR.XPATH('//*[ends-with(@resource-id,"list_search_results_filter_brand_tile_root_view")]')
    FLOAT_MESSAGE_TEXT = LOCATOR.ANDROID_TEXT('请同意隐私政策后查看更多精彩内容。')
    FLOAT_MESSAGE_AGREE_BUTTON = LOCATOR.XPATH('//android.widget.Button[@text="同意"]')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.SEARCH_INPUT)
            assert self._wait_until_displayed(self.LOGIN_BUTTON)
            assert self._wait_until_displayed(self.SIGNIN_BUTTON)
            assert self._wait_until_displayed(self.FLOAT_MESSAGE_TEXT)
            assert self._wait_until_displayed(self.FLOAT_MESSAGE_AGREE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def click_login_button(self):
        self._click(self.LOGIN_BUTTON)

    def click_signin_button(self):
        self._click(self.SIGNIN_BUTTON)

    def click_search_bar(self):
        self._click(self.SEARCH_INPUT)

    def click_member_benefits(self):
        self._click(self.ACTION_CARD_VIEWS.index(1))

    def click_brand_info(self):
        self.swipe.swipe_up()
        self._click(self.BRAND_CARD_VIEWS.index(1))

    def click_float_message_agree(self):
        self._click(self.FLOAT_MESSAGE_AGREE_BUTTON)

    def is_float_message_displayed(self) -> bool:
        try:
            assert self._wait_until_displayed(self.FLOAT_MESSAGE_TEXT)
            assert self._wait_until_displayed(self.FLOAT_MESSAGE_AGREE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Float message not in Page [{self.page_name}]: {e}')
            return False

    def get_image_from_brand_type(self, brand_type: Literal['奢华', '高端', '精选', '中端', '长住']):
        locator = LOCATOR.ANDROID_TEXT(brand_type).join('/..')
        assert self.swipe.swipe_to_element(locator)
        self.swipe.swipe_up()
        return self.generate_image(locator=locator)
