from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceInterestPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitleText')
    BACK_BUTTON = LOCATOR(value='返回')
    SPA_BUTTON = LOCATOR.ANDROID_TEXT('水疗')
    GOLF_BUTTON = LOCATOR.ANDROID_TEXT('高尔夫')
    ACTIVITY_BUTTON = LOCATOR.ANDROID_TEXT('活动')
    FITNESS_BUTTON = LOCATOR.ANDROID_TEXT('健身')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '兴趣和爱好'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) in ('与我们分享您的兴趣和爱好。',
                                                      '请告诉我们您的兴趣和爱好，以便我们在您入住万豪酒店期间视情况提供个性化体验。')
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SPA_BUTTON)
            assert self._wait_until_displayed(self.GOLF_BUTTON)
            assert self._wait_until_displayed(self.ACTIVITY_BUTTON)
            assert self._wait_until_displayed(self.FITNESS_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_spa_page(self):
        assert self._click(self.SPA_BUTTON)

    def go_to_golf_page(self):
        assert self._click(self.GOLF_BUTTON)

    def go_to_activity_page(self):
        assert self._click(self.ACTIVITY_BUTTON)

    def go_to_fitness_page(self):
        assert self._click(self.FITNESS_BUTTON)

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
