from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class AccountWishListPage(BasePages):
    TITLE = LOCATOR.XPATH('//*[ends-with(@resource-id,"wishlist_title_text_view")]')
    ADD_BUTTON = LOCATOR.XPATH('//*[ends-with(@resource-id,"collapsable_header_right_button_image_view")]')
    BACK_BUTTON = LOCATOR(value='返回')
    CREATE_TITLE = LOCATOR.ANDROID_ID('bottomSheetTitle')
    CREATE_SAVE_BUTTON = LOCATOR.ANDROID_ID('saveButton')
    CREATE_CLOSE_BUTTON = LOCATOR(value='关闭')
    CREATE_INPUT = LOCATOR.ANDROID_ID('innerTextField')
    DETAIL_TITLE = LOCATOR.XPATH('//*[ends-with(@resource-id,"collapsable_header_large_text_view")]')
    DETAIL_BACK_BUTTON = LOCATOR(value='返回')
    DETAIL_OPTION_BUTTON = LOCATOR(value='Wish List Options')
    DETAIL_BROWSER_BUTTON = LOCATOR.XPATH('//*[ends-with(@resource-id,"empty_state_start_browsing_button")]')

    def is_in_page(self):
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '我的收藏'
            assert self._wait_until_displayed(self.ADD_BUTTON)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def click_add_button(self):
        assert self._click(self.ADD_BUTTON)

    def is_create_bottom_sheet_displayed(self):
        try:
            assert self._wait_until_displayed(self.CREATE_TITLE)
            assert self._get_text(self.CREATE_TITLE) == '创建收藏清单'
            assert self._wait_until_displayed(self.CREATE_CLOSE_BUTTON)
            assert self._wait_until_displayed(self.CREATE_SAVE_BUTTON)
            assert self._wait_until_displayed(self.CREATE_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Create Bottom Sheet do not displayed [{self.page_name}]: {e}')
            return False

    def is_detail_displayed(self, folder_name):
        try:
            assert self._wait_until_displayed(self.DETAIL_TITLE)
            assert self._get_text(self.DETAIL_TITLE) == folder_name
            assert self._wait_until_displayed(self.DETAIL_BACK_BUTTON)
            assert self._wait_until_displayed(self.DETAIL_OPTION_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in detail page [{self.page_name}]: {e}')
            return False

    def click_create_button(self):
        assert self._click(self.ADD_BUTTON)

    def create(self, folder_name=None):
        if folder_name is None:
            folder_name = f'TEST-{self.faker_number()}'
        self._input_text(self.CREATE_INPUT, folder_name)
        assert self._click(self.CREATE_SAVE_BUTTON)
        return folder_name

    def find_folder(self, folder_name):
        if self.swipe.swipe_to_element(self.locator.text(folder_name)):
            return True
        if self.swipe.swipe_to_element(locator=self.locator.text(folder_name), direction='down'):
            return True
        return False

    def go_to_detail_page(self, folder_name):
        assert self._click(self.locator.text(folder_name))

    def remove_in_detail(self):
        assert self._click(self.DETAIL_OPTION_BUTTON)
        assert self._click(self.locator.text('删除此清单'))
        assert self._click(self.locator.xpath('//android.widget.Button[@text="删除"]'))
