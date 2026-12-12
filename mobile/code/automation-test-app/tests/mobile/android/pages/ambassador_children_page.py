from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorChildrenPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='返回')
    SUB_TITLE = LOCATOR.ANDROID_ID('pageDescription')
    CHILD_1_NAME_INPUT = LOCATOR.ANDROID_TEXT('儿童1姓名').join('/following-sibling::android.widget.EditText')
    CHILD_1_AGE_INPUT = LOCATOR.ANDROID_TEXT('儿童1年龄').join('/following-sibling::android.widget.EditText')
    CHILD_2_NAME_INPUT = LOCATOR.ANDROID_TEXT('儿童2姓名').join('/following-sibling::android.widget.EditText')
    CHILD_2_AGE_INPUT = LOCATOR.ANDROID_TEXT('儿童2年龄').join('/following-sibling::android.widget.EditText')
    SCROLL_VIEW = LOCATOR.ANDROID_ID('pageScroll')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '儿童'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '我们尊重您的隐私，且只会将信息用于更好地为您和家人提供帮助。'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.CHILD_1_NAME_INPUT)
            assert self._wait_until_displayed(self.CHILD_1_AGE_INPUT)
            assert self._wait_until_displayed(self.CHILD_2_NAME_INPUT)
            assert self._wait_until_displayed(self.CHILD_2_AGE_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_image_at_the_top(self):
        self.swipe.swipe_to_top()
        return self.generate_image(locator=self.SCROLL_VIEW)

    def get_image_at_the_bottom(self):
        self.swipe.swipe_to_bottom()
        return self.generate_image(locator=self.SCROLL_VIEW)
