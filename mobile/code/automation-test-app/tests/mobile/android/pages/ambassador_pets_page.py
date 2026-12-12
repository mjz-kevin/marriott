from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorPetsPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('pageDescription')
    BACK_BUTTON = LOCATOR(value='返回')
    SAVE_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    PET_1_NAME_INPUT = LOCATOR.ANDROID_TEXT('宠物1名称').join('/following-sibling::android.widget.EditText')
    PET_1_TYPE_INPUT = LOCATOR.ANDROID_TEXT('宠物1类型').join('/following-sibling::android.widget.EditText')
    PET_1_TRAVEL_INPUT = LOCATOR.ANDROID_TEXT('与您一同旅行？').join(
        '/following-sibling::android.widget.EditText').index(1)
    PET_2_NAME_INPUT = LOCATOR.ANDROID_TEXT('宠物2名称').join('/following-sibling::android.widget.EditText')
    PET_2_TYPE_INPUT = LOCATOR.ANDROID_TEXT('宠物2类型').join('/following-sibling::android.widget.EditText')
    PET_2_TRAVEL_INPUT = LOCATOR.ANDROID_TEXT('与您一同旅行？').join(
        '/following-sibling::android.widget.EditText').index(2)
    SCREEN_VIEW = SAVE_BUTTON.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '宠物'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '请介绍一下您的宠物'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SAVE_BUTTON)
            assert self._wait_until_displayed(self.PET_1_NAME_INPUT)
            assert self._wait_until_displayed(self.PET_1_TYPE_INPUT)
            assert self._wait_until_displayed(self.PET_1_TRAVEL_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def get_image_at_the_top(self):
        self.swipe.swipe_to_top()
        return self.generate_image(locator=self.SCREEN_VIEW)

    def get_image_at_the_bottom(self):
        self.swipe.swipe_to_bottom()
        return self.generate_image(locator=self.SCREEN_VIEW)
