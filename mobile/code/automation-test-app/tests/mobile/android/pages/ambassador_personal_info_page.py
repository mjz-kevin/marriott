from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorPersonalInfoPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitle')
    BACK_BUTTON = LOCATOR(value='返回')
    NAME_INPUT = LOCATOR.ANDROID_ID('nameField').join('//android.widget.EditText')
    OCCUPATION_INPUT = LOCATOR.ANDROID_ID('occupationField').join('//android.widget.EditText')
    SPOUSE_INPUT = LOCATOR.ANDROID_ID('spouseField').join('//android.widget.EditText')
    CHILDREN_BUTTON = LOCATOR.ANDROID_ID('childrenLink')
    PETS_BUTTON = LOCATOR.ANDROID_ID('petsLink')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '个人信息'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '请介绍一些关于您和家人的情况，便于我们更好地提升您的体验。'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.NAME_INPUT)
            assert self._wait_until_displayed(self.OCCUPATION_INPUT)
            assert self._wait_until_displayed(self.SPOUSE_INPUT)
            assert self._wait_until_displayed(self.CHILDREN_BUTTON)
            assert self._wait_until_displayed(self.PETS_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_children_page(self):
        assert self._click(self.CHILDREN_BUTTON)

    def go_to_pets_page(self):
        assert self._click(self.PETS_BUTTON)

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
