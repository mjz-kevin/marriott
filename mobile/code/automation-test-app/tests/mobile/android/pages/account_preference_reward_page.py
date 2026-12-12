from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceRewardPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    SAVE_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    POINT_RADIO_BUTTON = LOCATOR.ANDROID_ID('pointsRadioButton')
    MILE_RADIO_BUTTON = LOCATOR.ANDROID_ID('milesRadioButton')
    AIR_LINE_INPUT = LOCATOR.ANDROID_ID('airlineDropDown')
    FREQUENT_FLYER_INPUT = LOCATOR.ANDROID_ID('frequentFlyerDropDown')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '赚取与奖励'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SAVE_BUTTON)
            assert self._wait_until_displayed(self.POINT_RADIO_BUTTON)
            assert self._wait_until_displayed(self.MILE_RADIO_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
