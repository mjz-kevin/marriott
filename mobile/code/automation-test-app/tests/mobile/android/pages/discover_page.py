from datetime import datetime, date
from tests.utils.logger import logger
from ._base_pages import BasePages
from ...common.locator import LOCATOR


class DiscoverPage(BasePages):
    TITLE_INSPIRATION = LOCATOR.ANDROID_TEXT('旅途灵感')
    TITLE_POINTS = LOCATOR.ANDROID_TEXT('乐享积分')
    TITLE_BRANDS = LOCATOR.ANDROID_TEXT('品牌之家')

    def is_in_page(self, times=1) -> bool:
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE_INSPIRATION)
            assert self._wait_until_displayed(self.TITLE_POINTS)
            assert self._wait_until_displayed(self.TITLE_BRANDS)
            return True
        except AssertionError as e:
            if times < 2:
                self.is_in_page(times + 1)
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_inspiration_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE_INSPIRATION)
            assert self._wait_until_displayed(self.locator.text('值得探索的目的地'))
            assert self._wait_until_displayed(self.locator.text('换一换'))
            return True
        except AssertionError as e:
            logger.error(f'Not in Inspiration Page [{self.page_name}]: {e}')
            return False

    def is_in_points_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE_POINTS)
            assert self._wait_until_displayed(self.locator.text(' 会员日'))
            assert self._wait_until_displayed(self.locator.text('兑换积分'))
            assert self._wait_until_displayed(self.locator.text('赚取积分'))
            return True
        except AssertionError as e:
            logger.error(f'Not in Point Page [{self.page_name}]: {e}')
            return False

    def is_in_brands_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE_BRANDS)
            assert self._wait_until_displayed(self.locator.text('品牌活动'))
            assert self._wait_until_displayed(self.locator.text('了解我们的品牌'))
            assert self._wait_until_displayed(self.locator.text(
                '我们拥有非凡卓越的品牌组合，超30个品牌旗下9,000多家酒店覆盖141个国家和地区，为宾客呈现更加丰富的选择，去感受、体验并探索世界。'))
            return True
        except AssertionError as e:
            logger.error(f'Not in Brands Page [{self.page_name}]: {e}')
            return False

    def is_in_daily_poster_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.locator.id('currentDate'))
            assert self._get_text(self.locator.id('currentDate')) == date.today().strftime("%Y.%m.%d")
            assert self._wait_until_displayed(self.locator.id('posterPageDescription'))
            assert self._wait_until_displayed(self.locator.id('posterImage'))
            assert self._wait_until_displayed(self.locator.id('hotelName'))
            assert self._wait_until_displayed(self.locator.id('backToExploreButton'))
            return True
        except AssertionError as e:
            logger.error(f'Not in Brands Page [{self.page_name}]: {e}')
            return False
