from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AmbassadorPreferencePage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('subtitleText')
    BACK_BUTTON = LOCATOR(value='返回')
    PERSONAL_INFO_BUTTON = LOCATOR.ANDROID_TEXT('个人信息')
    AMBASSADOR_SERVICE_BUTTON = LOCATOR.ANDROID_TEXT('大使服务')
    EXPERIENCES_BUTTON = LOCATOR.ANDROID_TEXT('精彩体验')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '尊贵大使会员偏好'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(self.SUB_TITLE) == '分享更多有关您或家人的生活方式和兴趣的信息，有助于您的私人大使更好地为您提供帮助，满足您的旅行需要。'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.PERSONAL_INFO_BUTTON)
            assert self._wait_until_displayed(self.AMBASSADOR_SERVICE_BUTTON)
            assert self._wait_until_displayed(self.EXPERIENCES_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_personal_info_page(self):
        assert self._click(self.PERSONAL_INFO_BUTTON)

    def go_to_ambassador_service_page(self):
        assert self._click(self.AMBASSADOR_SERVICE_BUTTON)

    def go_to_experiences_page(self):
        assert self._click(self.EXPERIENCES_BUTTON)

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
