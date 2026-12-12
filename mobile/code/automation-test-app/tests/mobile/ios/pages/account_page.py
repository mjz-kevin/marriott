import time

from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from .base_pages import BasePages
from .home_page import HomePage
from .user_profile_page import UserProfilePage


class AccountPage(BasePages):
    SIGN_IN_ACTION_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "signInActionButton",
    )
    SIGN_IN_ACTION_LOCATORS = (
        SIGN_IN_ACTION_BUTTON,
        (
            AppiumBy.IOS_PREDICATE,
            'type == "XCUIElementTypeButton" AND (label == "登录" OR name == "登录")',
        ),
        (
            AppiumBy.IOS_CLASS_CHAIN,
            '**/XCUIElementTypeButton[`label == "登录"`]',
        ),
    )
    USER_ID_INPUT = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeTextField[`name == "textField"`]',
    )
    USER_PWD_INPUT = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeSecureTextField[`name == "secureTextField"`]',
    )
    SIGN_IN_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "signInButton",
    )
    SIGN_IN_SUBMIT_LOCATORS = (
        SIGN_IN_BUTTON,
        (
            AppiumBy.IOS_PREDICATE,
            'name == "signInButton" OR identifier == "signInButton"',
        ),
        (
            AppiumBy.IOS_CLASS_CHAIN,
            '**/XCUIElementTypeButton[`name == "signInButton"`]',
        ),
        (
            AppiumBy.IOS_PREDICATE,
            'type == "XCUIElementTypeButton" AND label == "登录"',
        ),
        (
            AppiumBy.IOS_PREDICATE,
            'type == "XCUIElementTypeButton" AND name == "登录"',
        ),
        (
            AppiumBy.IOS_CLASS_CHAIN,
            '**/XCUIElementTypeButton[`label == "登录"`]',
        ),
    )
    KEYBOARD_SIGN_IN_LOCATORS = (
        (
            AppiumBy.IOS_PREDICATE,
            'type == "XCUIElementTypeButton" AND (label == "登录" OR name == "登录")',
        ),
        (
            AppiumBy.IOS_PREDICATE,
            'type == "XCUIElementTypeButton" AND (label == "Go" OR label == "前往")',
        ),
    )

    PROFILE_ICON = (
        AppiumBy.ACCESSIBILITY_ID,
        "profileButton",
    )

    def is_login_button_displayed(self, timeout=5):
        return self.is_element_displayed(
            self.SIGN_IN_ACTION_BUTTON,
            timeout=timeout,
            name="check Login button on Account",
        )

    def click_profile_icon(self):
        return self.click(self.PROFILE_ICON, name="click profile icon")

    def switch_to_home_tab(self):
        return self.switch_to_tab("home")

    def _already_signed_in(self, timeout=5) -> bool:
        if self.is_element_displayed(
            self.PROFILE_ICON, timeout=timeout, name="profile icon on account"
        ):
            return True
        if self.is_login_button_displayed(timeout=2):
            return False
        if self.is_element_displayed(
            self.USER_ID_INPUT, timeout=2, name="sign-in form on account"
        ):
            return False
        return self.is_element_displayed(
            (AppiumBy.ACCESSIBILITY_ID, "tierText"),
            timeout=timeout,
            name="member tier on account",
        )

    def get_logged_in_account_number(self):
        self.switch_to_tab("account")
        if self.is_login_button_displayed(timeout=3):
            return None
        if not self._already_signed_in(timeout=3):
            return None

        if not self.click_profile_icon():
            return None

        profile_page = UserProfilePage(self.driver)
        if not profile_page.is_displayed(timeout=10):
            return None

        account_number = profile_page.get_account_number()
        profile_page.close()
        return account_number

    def logout(self):
        self.switch_to_tab("account")
        self.click_profile_icon()
        UserProfilePage(self.driver).logout()

    def _open_sign_in_form(self):
        if self.is_element_displayed(
            self.USER_ID_INPUT, timeout=2, name="check sign-in form"
        ):
            return True
        return self.click_any(
            self.SIGN_IN_ACTION_LOCATORS,
            timeout=10,
            name="click Sign In action",
        )

    def _submit_sign_in(self) -> bool:
        if self.click_any(
            self.KEYBOARD_SIGN_IN_LOCATORS, timeout=3, name="keyboard sign-in"
        ):
            return True

        pwd_field = self.wait_until_displayed(
            self.USER_PWD_INPUT, name="password field before submit"
        )
        if pwd_field:
            pwd_field.click()
            pwd_field.send_keys("\n")
            time.sleep(2)
            if not self.is_element_displayed(
                self.USER_PWD_INPUT, timeout=2, name="sign-in form after return"
            ):
                return True

        self._tap_to_dismiss_keyboard()
        time.sleep(0.5)

        if self.click_any(
            self.SIGN_IN_SUBMIT_LOCATORS, timeout=8, name="sign-in submit"
        ):
            return True

        for locator in self.SIGN_IN_SUBMIT_LOCATORS:
            el = self.wait_until_displayed(locator, timeout=3, name="scroll to sign-in")
            if not el:
                continue
            try:
                self.driver.execute_script(
                    "mobile: scroll", {"element": el, "toVisible": True}
                )
            except Exception:
                pass
            try:
                el.click()
                return True
            except Exception:
                self.tap_element_center(el)
                return True

        self.swipe.swipe_up()
        time.sleep(0.5)
        return self.click_any(
            self.SIGN_IN_SUBMIT_LOCATORS, timeout=5, name="sign-in submit after scroll"
        )

    def _wait_for_signed_in(self, timeout=45) -> bool:
        """Wait for login without tapping tab bar (often hidden behind loading sheets)."""
        deadline = time.time() + timeout
        home = HomePage(self.driver)
        tier = (AppiumBy.ACCESSIBILITY_ID, "tierText")
        while time.time() < deadline:
            home.close_bottom_pop_up_if_displayed_within_time(wait_time=1)
            if home.is_element_displayed(
                home.FIND_HOTEL_BUTTON, timeout=2, name="find hotel after login"
            ):
                return True
            if self.is_element_displayed(
                self.PROFILE_ICON, timeout=2, name="profile after login"
            ):
                return True
            if self.is_element_displayed(tier, timeout=2, name="tier after login"):
                return True
            if not self.is_login_button_displayed(timeout=2) and not self.is_element_displayed(
                self.USER_PWD_INPUT, timeout=2, name="sign-in form after submit"
            ):
                return True
            time.sleep(1)
        return False

    def _finish_login_and_go_home(self):
        home = HomePage(self.driver)
        home.close_bottom_pop_up_if_displayed_within_time(wait_time=8)
        if home.wait_until_clickable(
            home.FIND_HOTEL_BUTTON, timeout=20, name="home after login"
        ):
            return
        home.switch_to_tab("home")
        home.close_bottom_pop_up_if_displayed_within_time(wait_time=8)
        assert home.wait_until_clickable(
            home.FIND_HOTEL_BUTTON, timeout=60, name="home after login"
        ), "Home page did not load after sign-in"

    def login(self, user_id, user_pwd):
        self.switch_to_tab("account")
        if self._already_signed_in():
            logger.info("Already signed in — skip sign-in form")
            self._finish_login_and_go_home()
            return
        assert self._open_sign_in_form(), "Sign-in form did not open on Account tab"
        assert self.input_text(
            self.USER_ID_INPUT, user_id, name="input User ID", hide_keyboard=False
        ), "Failed to enter user ID"
        assert self.input_text(
            self.USER_PWD_INPUT, user_pwd, name="input User PWD", hide_keyboard=False
        ), "Failed to enter password"
        assert self._submit_sign_in(), "Failed to tap Sign In / submit login"
        assert self._wait_for_signed_in(), "Login did not complete (still guest on Account)"
        self._finish_login_and_go_home()
