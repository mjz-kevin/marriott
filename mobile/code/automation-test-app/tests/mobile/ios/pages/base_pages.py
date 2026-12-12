from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import (
    TimeoutException,
    StaleElementReferenceException,
    ElementClickInterceptedException,
    WebDriverException,
)
import time
from typing import Optional, Sequence, Tuple

from tests.mobile.common.locator import Locator
from tests.mobile.common.swipe_helper import SwipeHelper


class BasePages:
    HOME_TAB = (AppiumBy.ACCESSIBILITY_ID, "homeTabButton")
    EXPLORE_TAB = (AppiumBy.ACCESSIBILITY_ID, "discoverTabButton")
    TRIPS_TAB = (AppiumBy.ACCESSIBILITY_ID, "tripsTabButton")
    ACCOUNT_TAB = (AppiumBy.ACCESSIBILITY_ID, "accountTabButton")

    def __init__(self, driver):
        self.driver = driver
        self.swipe = SwipeHelper(self.driver)
        self.locator = Locator("ios")
        logger.info("BasePages init")

    def _click(self, locator, timeout=30, name=None, retries=1):
        return self.click(locator, timeout=timeout, name=name, retries=retries)

    def _wait_until_displayed(self, locator, timeout=30, name=None):
        return self.wait_until_displayed(locator, timeout=timeout, name=name)

    def switch_to_tab(self, tab):
        if tab == "home":
            return self.click(self.HOME_TAB, name="switch to Home tab")
        elif tab == "explore":
            return self.click(self.EXPLORE_TAB, name="switch to Explore tab")
        elif tab == "trips":
            return self.click(self.TRIPS_TAB, name="switch to Trips tab")
        elif tab == "account":
            return self.click(self.ACCOUNT_TAB, name="switch to Account tab")
        else:
            raise ValueError(f"Invalid tab: {tab}")

    def click(self, locator, timeout=30, name=None, retries=1):
        desc = name or (
            locator[1]
            if isinstance(locator, (list, tuple)) and len(locator) > 1
            else str(locator)
        )
        attempt = 0
        while attempt <= retries:
            attempt += 1
            try:
                logger.info(f"Click attempt {attempt}: waiting for {desc}")
                el = WebDriverWait(self.driver, timeout).until(
                    EC.element_to_be_clickable(locator)
                )
                el.click()
                logger.info(f"Clicked: {desc}")
                return True
            except (
                StaleElementReferenceException,
                ElementClickInterceptedException,
                WebDriverException,
            ) as e:
                logger.warning(f"Click attempt {attempt} failed for {desc}: {e}")
                time.sleep(0.5)
                continue
            except TimeoutException as e:
                logger.error(f"Timeout waiting for clickable element {desc}: {e}")
                return False
        logger.error(f"Failed to click {desc} after {retries + 1} attempts")
        return False

    def click_any(
        self, locators: Sequence[Tuple[str, str]], timeout=8, name="click any"
    ) -> bool:
        for locator in locators:
            if self.click(
                locator,
                timeout=timeout,
                retries=0,
                name=f"{name} ({locator[1]})",
            ):
                return True
        return False

    def tap_element_center(self, element) -> None:
        rect = element.rect
        x = int(rect["x"] + rect["width"] / 2)
        y = int(rect["y"] + rect["height"] / 2)
        self.driver.execute_script("mobile: tap", {"x": x, "y": y})

    def clear_text(self, locator, timeout=30, name=None):
        el = self.wait_until_displayed(locator, timeout=timeout, name=name)
        if not el:
            return False
        el.clear()
        return True

    def send_keys(self, text, name=None):
        desc = name or "send_keys to focused field"
        logger.info(desc)
        self.driver.switch_to.active_element.send_keys(text)
        return True

    def is_keyboard_shown(self) -> bool:
        try:
            return bool(self.driver.is_keyboard_shown())
        except Exception:
            return False

    def _tap_to_dismiss_keyboard(self):
        size = self.driver.get_window_size()
        x = int(size["width"] * 0.5)
        y = max(40, int(size["height"] * 0.12))
        self.driver.execute_script("mobile: tap", {"x": x, "y": y})

    def hide_keyboard(self, name: Optional[str] = None) -> bool:
        """Dismiss the iOS system keyboard if it is visible."""
        desc = name or "hide iOS keyboard"
        if not self.is_keyboard_shown():
            logger.info(f"{desc}: keyboard not shown")
            return True
        logger.info(desc)
        for strategy in (
            self._tap_to_dismiss_keyboard,
            lambda: self.driver.hide_keyboard("tapOutside"),
            lambda: self.driver.hide_keyboard(),
        ):
            try:
                strategy()
                time.sleep(0.3)
                if not self.is_keyboard_shown():
                    return True
            except Exception as exc:
                logger.debug(f"{desc} fallback failed: {exc}")
        logger.warning(f"{desc}: keyboard may still be visible")
        return not self.is_keyboard_shown()

    def input_text(self, locator, text, timeout=30, name=None, hide_keyboard=True):
        desc = name or (
            locator[1]
            if isinstance(locator, (list, tuple)) and len(locator) > 1
            else str(locator)
        )
        try:
            logger.info(f"Waiting to input text into: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            el.click()
            el.clear()
            el.send_keys(text)
            logger.info(f"Input text into: {desc}")
            if hide_keyboard:
                self.hide_keyboard(name=f"after {desc}")
            return True
        except TimeoutException as e:
            logger.error(f"Timeout waiting for element to input text {desc}: {e}")
            return False

    def wait_until_clickable(self, locator, timeout=30, name=None):
        desc = name or (
            locator[1]
            if isinstance(locator, (list, tuple)) and len(locator) > 1
            else str(locator)
        )
        try:
            logger.info(f"Waiting until clickable: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.element_to_be_clickable(locator)
            )
            logger.info(f"Element is clickable: {desc}")
            return el
        except TimeoutException as e:
            logger.error(f"Timeout waiting for clickable element {desc}: {e}")
            return None

    def is_element_displayed(self, locator, timeout=10, name=None):
        desc = name or (
            locator[1]
            if isinstance(locator, (list, tuple)) and len(locator) > 1
            else str(locator)
        )
        try:
            logger.info(f"Checking if element is displayed: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            displayed = el.is_displayed()
            logger.info(f"Element displayed status for {desc}: {displayed}")
            return displayed
        except TimeoutException:
            logger.info(f"Element not displayed within timeout: {desc}")
            return False

    def wait_until_displayed(self, locator, timeout=30, name=None):
        desc = name or (
            locator[1]
            if isinstance(locator, (list, tuple)) and len(locator) > 1
            else str(locator)
        )
        try:
            logger.info(f"Waiting until element is displayed: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            logger.info(f"Element is displayed: {desc}")
            return el
        except TimeoutException as e:
            logger.error(f"Timeout waiting for element to be displayed {desc}: {e}")
            return None
