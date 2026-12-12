from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR
from ...common.user_type import UserType


class AccountBenefitPage(BasePages):
    BACK_BUTTON = LOCATOR.ANDROID_ID('backButton')
    HEADER_VIEW = LOCATOR.ANDROID_ID('headerScroll')
    ITEMS_VIEW = LOCATOR.ANDROID_ID('pageScroll')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.HEADER_VIEW)
            assert self._wait_until_displayed(self.ITEMS_VIEW)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_header_image(self):
        return self.generate_image(locator=self.HEADER_VIEW)

    def get_items_image(self, user_type: UserType):
        if user_type == UserType.silver_user:
            self._wait_until_displayed(self.locator.text('75% 奖励积分'))
        return self.generate_image(locator=self.ITEMS_VIEW)

    def get_items_image_baseline(self, user_type: UserType) -> str:
        if user_type == UserType.silver_user:
            if not self._wait_until_displayed(self.locator.text('75% 奖励积分'), timeout=5):
                return f'account_benefit_items_by_user_{user_type.value}_not_full'
        return f'account_benefit_items_by_user_{user_type.value}'
