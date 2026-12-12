from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountProfilePage(BasePages):
    """
    :baseline tests/mobile/android/visual_check/baselines/account_profile_at_the_top_by_user_ProfileUser.png
    :baseline tests/mobile/android/visual_check/baselines/account_profile_at_the_bottom_by_user_ProfileUser.png
    """
    BACK_BUTTON = LOCATOR(value='关闭')
    PROFILE_ICON = LOCATOR.ANDROID_ID('profileIcon')
    MEMBER_NAME_TEXT = LOCATOR.ANDROID_ID('memberName')
    MEMBER_JOIN_DATE_TEXT = LOCATOR.ANDROID_ID('memberJoinDate')
    ACCOUNT_NUMBER_TEXT = LOCATOR.ANDROID_ID('accountNumber')
    ACCOUNT_NUMBER_COPY_BUTTON = LOCATOR.ANDROID_ID('copyNumberIcon')
    LIFETIME_PROGRESS_BUTTON = LOCATOR.ANDROID_ID('lifetimeProgress')
    PERSONAL_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="个人信息"]')
    WALLET_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="钱包"]')
    PREFERENCE_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="偏好"]')
    VERIFIED_SPECIAL_RATE_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="rowTitle" and @text="经认证的特别房价"]')
    SECURITY_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="安全"]')
    MEMBER_SUPPORT_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="会员支持服务"]')
    COLLECTED_PERSONAL_INFO_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="rowTitle" and @text="个人信息收集清单"]')
    INFO_SHARED_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="rowTitle" and @text="第三方信息共享清单"]')
    PRIVACY_ACCOUNT_MANAGEMENT_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="rowTitle" and @text="隐私和账户管理"]')
    SIGN_OUT_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@resource-id="rowTitle" and @text="退出"]')
    SCROLL_VIEW = LOCATOR.ANDROID_ID('profileHubScroll')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.PROFILE_ICON)
            assert self._wait_until_displayed(self.MEMBER_NAME_TEXT)
            assert self._wait_until_displayed(self.MEMBER_JOIN_DATE_TEXT)
            assert self._wait_until_displayed(self.ACCOUNT_NUMBER_TEXT)
            assert self._wait_until_displayed(self.ACCOUNT_NUMBER_COPY_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_preference_page(self):
        assert self._click(self.PREFERENCE_BUTTON)

    def go_to_lifetime_progress_page(self):
        assert self._click(self.LIFETIME_PROGRESS_BUTTON)

    def go_to_collected_personal_info_page(self):
        assert self.swipe.swipe_to_element(self.COLLECTED_PERSONAL_INFO_BUTTON)
        assert self._click(self.COLLECTED_PERSONAL_INFO_BUTTON)

    def go_to_wallet_page(self):
        assert self._click(self.WALLET_BUTTON)

    def get_image_at_the_top(self):
        self.swipe.swipe_to_top()
        assert self._wait_until_displayed(self.LIFETIME_PROGRESS_BUTTON)
        return self.generate_image(locator=self.SCROLL_VIEW)

    def get_image_at_the_bottom(self):
        self.swipe.swipe_to_bottom()
        assert self._wait_until_displayed(self.SIGN_OUT_BUTTON)
        return self.generate_image(locator=self.SCROLL_VIEW)
