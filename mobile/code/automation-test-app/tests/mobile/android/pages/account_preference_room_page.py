from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountPreferenceRoomPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    SUB_TITLE = LOCATOR.ANDROID_ID('preferenceDescription')
    BACK_BUTTON = LOCATOR(value='返回')
    SAVE_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    FEATHER_FREE_ROOM_REQUEST_BUTTON = LOCATOR.ANDROID_ID('toggleSwitch')
    ACCESSIBILITY_BUTTON = LOCATOR.ANDROID_TEXT('无障碍设施')
    ROOM_LOCATION_BUTTON = LOCATOR.ANDROID_TEXT('客房位置')
    PILLOW_TYPE_BUTTON = LOCATOR.ANDROID_TEXT('枕头类型')
    SCREEN_VIEW = TITLE.parent.parent.parent

    def is_in_page(self):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '管理客房偏好'
            assert self._wait_until_displayed(self.SUB_TITLE)
            assert self._get_text(
                self.SUB_TITLE) == '请在下面分享您的住宿偏好。仅在有空房时预订才能保证无障碍客房。请选择无障碍房型，点击“保存偏好”查看空房情况。我们将竭尽全力满足您的额外偏好，但入住时可能无法保证。'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.SAVE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def select_feather_free_room(self, visual_check, switch_on=True):
        actual = self.generate_image(locator=self.FEATHER_FREE_ROOM_REQUEST_BUTTON)
        try:
            visual_check('toggle_switch_off', actual)
            toggle_switch = False
        except AssertionError as e:
            visual_check('toggle_switch_on', actual)
            toggle_switch = True
        if toggle_switch == switch_on:
            # 开关符合预期则跳过点击
            return
        assert self._click(self.FEATHER_FREE_ROOM_REQUEST_BUTTON)

    def select_feather_free_pillow(self):
        assert self.swipe.swipe_to_element(self.PILLOW_TYPE_BUTTON)
        assert self._click(self.PILLOW_TYPE_BUTTON)
        assert self._click(self.locator.text('额外的羽绒枕'))
        self.action.back()

    def click_save_button(self):
        assert self._click(self.SAVE_BUTTON)

    def is_error_message_for_feather_display(self):
        try:
            assert self._wait_until_displayed(self.locator.text('无法同时满足额外羽毛枕头和无羽毛客房的条件。'))
            assert self._wait_until_displayed(self.locator.text('取消'))
            return True
        except AssertionError as e:
            logger.error(f'Not Displayed Error Message for Feather [{self.page_name}]: {e}')
            return False

    def get_screen_image(self):
        return self.generate_image(locator=self.SCREEN_VIEW)
