from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class LandingPage(BasePages):
    AGREE_PRIVACY_POLICY_BUTTON = LOCATOR.ANDROID_TEXT('我同意')
    DISAGREE_PRIVACY_POLICY_BUTTON = LOCATOR.ANDROID_TEXT('我不同意')
    LOGIN_BUTTON = LOCATOR.ANDROID_TEXT('登录')
    SIGNIN_BUTTON = LOCATOR.ANDROID_TEXT('免费注册')
    CONTINUE_AS_GUEST_BUTTON = LOCATOR.ANDROID_TEXT('以访客模式继续')
    EMULATOR_POPUP_NOT_DISPLAY_BUTTON = LOCATOR.XPATH('//android.widget.Button[@text="不再显示"]')
    ADS_SKIP_BUTTON = LOCATOR.XPATH('//android.widget.TextView[starts-with(@text,"跳过")]')
    ADS_BOOK_NOW_BUTTON = LOCATOR.XPATH('//android.widget.TextView[@text="立即登记" or @text="立即预订"]')

    def __init__(self, driver):
        super().__init__(driver)
        self.emulator_popup()

    def agree_privacy_policy(self):
        if self._wait_until_displayed(self.AGREE_PRIVACY_POLICY_BUTTON, 10):
            self._click(
                self.AGREE_PRIVACY_POLICY_BUTTON,
                name="click Agree Privacy Policy Button"
            )

    def disagree_privacy_policy(self):
        assert self._wait_until_displayed(self.DISAGREE_PRIVACY_POLICY_BUTTON, 10)
        self._click(
            self.DISAGREE_PRIVACY_POLICY_BUTTON,
            name="click Disagree Privacy Policy Button"
        )

    def is_in_privacy_policy(self):
        try:
            assert self._wait_until_displayed(self.locator.text('温馨提示'))
            assert self._wait_until_displayed(self.AGREE_PRIVACY_POLICY_BUTTON)
            assert self._wait_until_displayed(self.DISAGREE_PRIVACY_POLICY_BUTTON)
            page_source = self.driver.page_source
            assert ('欢迎使用万豪旅享家手机应用程序。使用该应用程序需遵守《使用条款》、'
                    '《万豪旅享家细则及条款》和《万豪国际集团全球隐私声明 》（下称“万豪政策”）。') in page_source
            assert '其中，《万豪国际集团全球隐私声明》当中规定了包括以下在内的重要内容：' in page_source
            assert '我们收集的数据' in page_source
            assert '我们为何收集您的数据' in page_source
            assert '您的数据由您选择：您的隐私偏好及权利' in page_source
            assert '数据的跨境传输' in page_source
            assert '您可以点击以上万豪政策的链接阅读详细内容。' in page_source
            assert '如您希望使用应用程序，请点击“我同意”确认您已经阅读并接受万豪政策。我们感谢您的理解与支持。' in page_source
            return True
        except AssertionError as e:
            logger.error(f'Not display Privacy Policy [{self.page_name}]: {e}')
            return False

    def is_in_disagree_privacy_policy_double_confirm(self):
        try:
            assert self._wait_until_displayed(self.locator.text('温馨提示'))
            page_source = self.driver.page_source
            assert ('您需同意我们的《使用条款》及《万豪集团中国大陆隐私声明》（合称“万豪政策”）才能使用该应用程序的完整功能。'
                    '若您不同意万豪政策，您仍然可以使用该应用程序的浏览模式。') in page_source
            assert '进入浏览模式' in page_source
            assert '同意万豪政策' in page_source
            return True
        except AssertionError as e:
            logger.error(f'Not in Privacy Policy double confirm [{self.page_name}]: {e}')
            return False

    def agree_privacy_policy_on_double_confirm(self):
        assert self._click(self.locator.xpath('//android.widget.Button[@text="同意万豪政策"]'))

    def go_to_browser_mode(self):
        assert self._click(self.locator.xpath('//android.widget.Button[@text="进入浏览模式"]'))

    def from_grand_new_install_to_guest_home_page(self):
        self.agree_privacy_policy()
        self._click(self.CONTINUE_AS_GUEST_BUTTON, name="click Continue as Guest Button")

    def is_in_welcome_page(self):
        try:
            assert self._wait_until_displayed(self.LOGIN_BUTTON)
            assert self._wait_until_displayed(self.CONTINUE_AS_GUEST_BUTTON)
            assert self._wait_until_displayed(self.CONTINUE_AS_GUEST_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Welcome page [{self.page_name}]: {e}')
            return False

    def go_to_login_page(self):
        assert self._click(self.LOGIN_BUTTON, name="click Login Button")

    def go_to_home_page(self):
        assert self._click(self.CONTINUE_AS_GUEST_BUTTON, name="click Continue as Guest Button")

    def emulator_popup(self):
        if self.driver.capabilities['deviceUDID'].startswith('emulator'):
            if self._wait_until_displayed(self.EMULATOR_POPUP_NOT_DISPLAY_BUTTON, 3):
                assert self._click(self.EMULATOR_POPUP_NOT_DISPLAY_BUTTON, name="Close Emulator Popup")

    def is_ads_displayed(self, timeout=30):
        if self._wait_until_displayed(self.ADS_SKIP_BUTTON, timeout=timeout):
            return True
        return False

    def click_ads_skip_button(self):
        assert self._wait_until_displayed(self.ADS_SKIP_BUTTON)
        assert self._click(self.ADS_SKIP_BUTTON)

    def click_ads_book_now_button(self):
        assert self._wait_until_displayed(self.ADS_BOOK_NOW_BUTTON)
        assert self._click(self.ADS_BOOK_NOW_BUTTON)
