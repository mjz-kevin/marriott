from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceFoodPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitleText')
    BACK_BUTTON = LOCATOR(value='返回')
    FOOD_BUTTON = LOCATOR.ANDROID_TEXT('餐食')
    DIETARY_BUTTON = LOCATOR.ANDROID_TEXT('饮食偏好')
    BEVERAGE_BUTTON = LOCATOR.ANDROID_TEXT('饮品')
    WINE_BUTTON = LOCATOR.ANDROID_TEXT('啤酒、葡萄酒和烈酒')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '餐饮'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) in ('请标明您的餐饮偏好。',
                                                      '请告诉我们您的兴趣和爱好，以便我们在您入住万豪酒店期间视情况提供个性化体验。')
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.FOOD_BUTTON)
            assert self._wait_until_displayed(self.DIETARY_BUTTON)
            assert self._wait_until_displayed(self.BEVERAGE_BUTTON)
            assert self._wait_until_displayed(self.WINE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_food_page(self):
        assert self._click(self.FOOD_BUTTON)

    def go_to_dietary_page(self):
        assert self._click(self.DIETARY_BUTTON)

    def go_to_beverage_page(self):
        assert self._click(self.BEVERAGE_BUTTON)

    def go_to_wine_page(self):
        assert self._click(self.WINE_BUTTON)

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
