from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferencePage(BasePages):
    """
    :baseline tests/mobile/android/visual_check/baselines/account_preference_non-ambassador.png

    """
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    INTERESTS_BUTTON = LOCATOR.ANDROID_TEXT('兴趣和爱好')
    FOOD_BUTTON = LOCATOR.ANDROID_TEXT('餐饮')
    ROOM_BUTTON = LOCATOR.ANDROID_TEXT('客房与住宿')
    REWARD_BUTTON = LOCATOR.ANDROID_TEXT('赚取与奖励')
    COMMUNICATION_BUTTON = LOCATOR.ANDROID_TEXT('通讯')
    FOLIO_BUTTON = LOCATOR.ANDROID_TEXT('账单送达')
    AMBASSADOR_PREFERENCE_BUTTON = LOCATOR.ANDROID_TEXT('大使会员偏好')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '偏好'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.INTERESTS_BUTTON)
            assert self._wait_until_displayed(self.FOOD_BUTTON)
            assert self._wait_until_displayed(self.ROOM_BUTTON)
            assert self._wait_until_displayed(self.REWARD_BUTTON)
            assert self._wait_until_displayed(self.COMMUNICATION_BUTTON)
            assert self._wait_until_displayed(self.FOLIO_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_ambassador_preference_displayed(self):
        try:
            assert self._wait_until_displayed(self.AMBASSADOR_PREFERENCE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not appear Ambassador Preference [{self.page_name}]: {e}')
            return False

    def go_to_interest_page(self):
        assert self._click(self.INTERESTS_BUTTON)

    def go_to_food_page(self):
        assert self._click(self.FOOD_BUTTON)

    def go_to_room_page(self):
        assert self._click(self.ROOM_BUTTON)

    def go_to_reward_page(self):
        assert self._click(self.REWARD_BUTTON)

    def go_to_communication_page(self):
        assert self._click(self.COMMUNICATION_BUTTON)

    def go_to_folio_page(self):
        assert self._click(self.FOLIO_BUTTON)

    def go_to_ambassador_preference_page(self):
        assert self._click(self.AMBASSADOR_PREFERENCE_BUTTON)

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
