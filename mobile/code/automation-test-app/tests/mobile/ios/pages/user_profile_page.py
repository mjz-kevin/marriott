from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class UserProfilePage(BasePages):
    CLOSE_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "dismissButton",
    )
    ACCOUNT_NUMBER = (
        AppiumBy.ACCESSIBILITY_ID,
        "customerId",
    )
    SIGN_OUT_BUTTON = (
        AppiumBy.ACCESSIBILITY_ID,
        "signOut",
    )
    CONFIRM_SIGN_OUT_BUTTON = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeAlert/**/XCUIElementTypeButton[`name == "退出"`]',
    )

    def is_displayed(self, timeout=10):
        return self.is_element_displayed(
            self.ACCOUNT_NUMBER, timeout=timeout, name="check User Profile page"
        )

    def get_account_number(self):
        element = self.wait_until_displayed(
            self.ACCOUNT_NUMBER, timeout=10, name="wait account number"
        )
        if not element:
            return None
        return (element.text or element.get_attribute("label") or "").strip()

    def scroll_to_sign_out(self):
        for _ in range(8):
            if self.is_element_displayed(
                self.SIGN_OUT_BUTTON, timeout=2, name="check Sign Out button"
            ):
                return True
            self.driver.execute_script("mobile: scroll", {"direction": "down"})
        return self.is_element_displayed(
            self.SIGN_OUT_BUTTON, timeout=3, name="check Sign Out button after scroll"
        )

    def logout(self):
        self.scroll_to_sign_out()
        self.click(self.SIGN_OUT_BUTTON, name="click Sign Out")
        self.click(self.CONFIRM_SIGN_OUT_BUTTON, name="confirm Sign Out on alert")

    def close(self):
        self.click(self.CLOSE_BUTTON, name="close User Profile page")
