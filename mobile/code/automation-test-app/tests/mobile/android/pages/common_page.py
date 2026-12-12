import time
from tests.utils.logger import logger
from ._base_pages import BasePages
from ..utils.generate_context import Context
from ...common.locator import LOCATOR


class CommonPage(BasePages):
    BACK_BUTTON = LOCATOR(value='返回')
    SHORTCUT_BOOK_BUTTON = LOCATOR.ANDROID_TEXT('预订')
    SHORTCUT_TRIPS_BUTTON = LOCATOR.ANDROID_TEXT('行程')
    SHORTCUT_ACCOUNT_BUTTON = LOCATOR.ANDROID_TEXT('账户')

    def is_text_in_page(self, text):
        if self._wait_until_displayed(self.locator.text(text), timeout=5):
            return True
        page_source = self.driver.page_source
        if text in page_source:
            return True
        return False

    @classmethod
    def get_app_locator(cls, app_name) -> LOCATOR:
        return LOCATOR.XPATH(f'//android.widget.TextView[@content-desc="{app_name}" '
                             'and @resource-id="com.google.android.apps.nexuslauncher:id/icon"]')

    def long_press_marriott(self, context: Context):
        self.action.home()
        time.sleep(3)
        self.swipe.swipe_up(distance=0.6, duration=100)
        time.sleep(3)
        app_locator = self.get_app_locator(context.app_info.app_name)
        assert self.swipe.swipe_to_element(app_locator)
        assert self._long_press(app_locator)

    def click_shortcut_book(self):
        assert self._wait_until_displayed(self.SHORTCUT_BOOK_BUTTON)
        assert self._click(self.SHORTCUT_BOOK_BUTTON)

    def click_shortcut_trips(self):
        assert self._wait_until_displayed(self.SHORTCUT_TRIPS_BUTTON)
        assert self._click(self.SHORTCUT_TRIPS_BUTTON)

    def click_shortcut_account(self):
        assert self._wait_until_displayed(self.SHORTCUT_ACCOUNT_BUTTON)
        assert self._click(self.SHORTCUT_ACCOUNT_BUTTON)

    def open_by_app_name(self, context: Context):
        if self._wait_until_displayed(self.locator.text('打开方式'), timeout=5):
            app_locator = LOCATOR.ANDROID_ID('android:id/tabcontent').join(
                f'//android.widget.TextView[@text="{context.app_info.app_name}"]')
            assert self._wait_until_displayed(app_locator)
            assert self._click(app_locator)
            assert self._click(LOCATOR.ANDROID_ID('android:id/button_once'))

        elif self._wait_until_displayed(self.locator.text('使用其他应用'), timeout=5):
            app_locator = LOCATOR.ANDROID_TEXT(f'使用{context.app_info.app_name}打开')
            assert self._wait_until_displayed(app_locator)
            assert self._click(self.locator.xpath('//android.widget.Button[@text="仅此一次"]'))
        else:
            logger.info('Not found 打开方式')
            return

    def back(self):
        if self._wait_until_displayed(self.BACK_BUTTON, timeout=5):
            assert self._click(self.BACK_BUTTON)
        else:
            self.action.back()
