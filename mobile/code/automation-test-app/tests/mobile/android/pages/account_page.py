import time
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.utils.ai_locator_xpath import AILocatorXPATH
from tests.mobile.common.locator import LOCATOR


class AccountPage(BasePages):
    PERSONAL_BUTTON = LOCATOR(value='个人资料')
    MEMBER_CARD_BUTTON = LOCATOR(value='会员卡')
    MEMBER_NAME_TEXT = LOCATOR.ANDROID_ID('memberName')
    ENROLLMENT_DATE_TEXT = LOCATOR.ANDROID_ID('enrollmentDate')
    MEMBER_LEVEL_TEXT = LOCATOR.ANDROID_ID('memberLevelText')
    EXCLUSIVE_BENEFIT_BUTTON = LOCATOR.ANDROID_ID('exclusiveBenefitButton')
    WISH_LIST = LOCATOR.ANDROID_TEXT('我的收藏')
    WALLET_BUTTON = LOCATOR.ANDROID_TEXT('查看钱包')
    WISH_LIST_VIEW_ALL_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="我的收藏"]/following-sibling::android.view.View[@resource-id="viewMoreButton"]'
    )
    BOTTOM_SHEET = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"design_bottom_sheet")]'
    )

    def __init__(self, driver):
        super().__init__(driver)
        self.ai_locator = AILocatorXPATH()

    def is_in_page_by_member(self, timeout=15):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.PERSONAL_BUTTON, timeout=timeout)
            assert self._wait_until_displayed(self.MEMBER_CARD_BUTTON, timeout=timeout)
            assert self._wait_until_displayed(self.MEMBER_NAME_TEXT, timeout=timeout)
            assert self._wait_until_displayed(self.ENROLLMENT_DATE_TEXT, timeout=timeout)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_profile_page(self):
        assert self._click(self.PERSONAL_BUTTON)

    def go_to_wallet_page(self):
        assert self._click(self.WALLET_BUTTON)

    def go_to_exclusive_benefit_page(self):
        assert self._click(self.EXCLUSIVE_BENEFIT_BUTTON)

    def find_wish_list(self):
        assert self.swipe.swipe_to_element(self.WISH_LIST)
        self.swipe.swipe_up()

    def go_to_wish_list_page(self):
        assert self._click(self.WISH_LIST_VIEW_ALL_BUTTON)

    def check_property_in_wish_list(self, property_name=None, folder_name=None):
        assert property_name or folder_name, 'need one parameter at least'
        if property_name:
            assert self._wait_until_displayed(self.locator.text(property_name))
        if folder_name:
            assert self._wait_until_displayed(self.locator.text(folder_name.upper()))

    def remove_folder_in_wish_list(self, folder_name):
        assert self.swipe.swipe_to_element(self.WISH_LIST)
        self._click(self.WISH_LIST_VIEW_ALL_BUTTON)
        time.sleep(1)
        title_locator = LOCATOR.XPATH(
            '//android.widget.TextView[ends-with(@resource-id,"wishlist_title_text_view") and @text="我的收藏"]'
        )
        assert self._wait_until_displayed(title_locator), 'Not in page [My Favorites]'
        assert self.swipe.swipe_to_element(self.locator.text(folder_name))
        assert self._click(self.locator.text(folder_name))
        assert self._click(LOCATOR(value='Wish List Options'))
        assert self._click(self.locator.text('删除此清单'))
