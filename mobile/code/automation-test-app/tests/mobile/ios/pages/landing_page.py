from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages
from .home_page import HomePage


class LandingPage(BasePages):
    AGREE_PRIVACY_POLICY_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "我同意" OR name == "我同意"',
    )
    LOGIN_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "登录" OR name == "登录"',
    )
    SKIP_LOGIN_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "onboarding_recipe_b_skip_text_view",
    )
    CONTINUE_AS_GUEST_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "以访客模式继续" OR name == "以访客模式继续"',
    )

    def __init__(self, driver):
        super().__init__(driver)

    def handle_onboarding_if_present(self):
        if self.is_element_displayed(
            self.AGREE_PRIVACY_POLICY_BUTTON,
            timeout=5,
            name="check Agree Privacy Policy Button",
        ):
            self.click(
                self.AGREE_PRIVACY_POLICY_BUTTON,
                name="click Agree Privacy Policy Button",
            )

    def from_grand_new_install_to_guest_home_page(self):
        if self.is_element_displayed(
            self.AGREE_PRIVACY_POLICY_BUTTON,
            timeout=8,
            name="check Agree Privacy Policy Button",
        ):
            self.click(
                self.AGREE_PRIVACY_POLICY_BUTTON,
                name="click Agree Privacy Policy Button",
            )
        if self.is_element_displayed(
            self.SKIP_LOGIN_BUTTON, timeout=5, name="check Skip Login Button"
        ):
            self.click(self.SKIP_LOGIN_BUTTON, name="click Skip Login Button")
        if self.is_element_displayed(
            self.CONTINUE_AS_GUEST_BUTTON,
            timeout=5,
            name="check Continue as Guest Button",
        ):
            self.click(
                self.CONTINUE_AS_GUEST_BUTTON, name="click Continue as Guest Button"
            )
        HomePage(self.driver).switch_to_tab("home")
        if HomePage(self.driver).is_element_displayed(
            HomePage.DISMISS_PUSH_OPT_IN_BUTTON,
            timeout=3,
            name="check push opt-in dismiss",
        ):
            HomePage(self.driver).click(
                HomePage.DISMISS_PUSH_OPT_IN_BUTTON, name="dismiss push opt-in"
            )
        self.wait_until_clickable(
            HomePage.FIND_HOTEL_BUTTON, name="wait Find Hotel Button"
        )

    def from_grand_new_install_to_user_login_page(self, user_type):
        self.click(
            self.AGREE_PRIVACY_POLICY_BUTTON, name="click Agree Privacy Policy Button"
        )
        if user_type == "guest":
            self.click(self.SKIP_LOGIN_BUTTON, name="click Skip Login Button")
            self.click(
                self.CONTINUE_AS_GUEST_BUTTON, name="click Continue as Guest Button"
            )
            self.wait_until_clickable(
                HomePage.FIND_HOTEL_BUTTON, name="wait Find Hotel Button"
            )
        elif user_type in ["PlatinumUser", "AmbassadorUser"]:
            self.click(self.LOGIN_BUTTON, name="click Login Button")
