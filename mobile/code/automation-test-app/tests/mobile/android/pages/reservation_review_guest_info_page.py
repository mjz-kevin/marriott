from tests.mobile.common.locator import LOCATOR
from tests.utils.logger import logger
from ._base_pages import BasePages


class ReservationReviewGuestInfoPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="宾客信息"]',
    )
    BACK_BUTTON = LOCATOR(value='返回')
    DONE_BUTTON = LOCATOR.ANDROID_TEXT('保存')
    EMAIL_INPUT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="电子邮箱"]/following-sibling::android.widget.EditText'
    )
    FIRST_NAME_INPUT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="名字"]/following-sibling::android.widget.EditText'
    )
    LAST_NAME_INPUT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="姓氏"]/following-sibling::android.widget.EditText'
    )
    MOBILE_COUNTRY_CODE_DROPDOWN = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_country_code_drop_down")]//android.widget.EditText'
    )
    MOBILE_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_mobile_edit_text")]//android.widget.EditText'
    )
    COUNTRY_REGION_DROPDOWN = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_country_drop_down")]//android.widget.EditText'
    )
    STREET_ADDRESS_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_street_address_edit_text")]//android.widget.EditText'
    )
    STREET_ADDRESS_2_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_street_address2_edit_text")]//android.widget.EditText'
    )
    CITY_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_city_edit_text")]//android.widget.EditText'
    )
    STATE_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_page_state_edit_text")]//android.widget.EditText'
    )
    ZIP_CODE_INPUT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"guest_info_zip_code_edit_text")]//android.widget.EditText'
    )

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.DONE_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_option_params(self) -> bool:
        self.swipe.swipe_up()
        try:
            assert self._wait_until_displayed(self.STREET_ADDRESS_INPUT)
            assert self._wait_until_displayed(self.STREET_ADDRESS_2_INPUT)
            assert self._wait_until_displayed(self.CITY_INPUT)
            assert self._wait_until_displayed(self.STATE_INPUT)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def input_fields(
            self, *,
            email, first_name, last_name, mobile,
            country_code='86', region='中国',
            stree_address=None, stree_address_2=None, city=None,
            state=None, zip_code=None
    ):
        if self._wait_until_displayed(self.EMAIL_INPUT, timeout=5) is None:
            self.swipe.swipe_to_top()
        assert self._input_text(self.EMAIL_INPUT, email)
        assert self._input_text(self.FIRST_NAME_INPUT, first_name)
        assert self._input_text(self.LAST_NAME_INPUT, last_name)
        if self._get_text(self.MOBILE_COUNTRY_CODE_DROPDOWN) != f'+{country_code}':
            assert self._click(self.MOBILE_COUNTRY_CODE_DROPDOWN)
            assert self._wait_until_displayed(self.locator.text('国家/地区代码'))
            # todo
        self._input_text(self.MOBILE_INPUT, mobile)
        if self._get_text(self.COUNTRY_REGION_DROPDOWN) != region:
            pass
            # todo
        if stree_address:
            assert self._input_text(self.STREET_ADDRESS_INPUT, stree_address)
        if stree_address_2:
            assert self._input_text(self.STREET_ADDRESS_2_INPUT, stree_address_2)
        self.swipe.swipe_up()
        if city:
            assert self._input_text(self.CITY_INPUT, city)
        if state:
            assert self._input_text(self.STATE_INPUT, state)
        if zip_code:
            assert self._input_text(self.ZIP_CODE_INPUT, zip_code)
        assert self._click(self.DONE_BUTTON)

    def clear_input_fields(self, stree_address=None, stree_address_2=None, city=None, ):
        if stree_address:
            self._clear(self.STREET_ADDRESS_INPUT, stree_address)
        if stree_address_2:
            self._clear(self.STREET_ADDRESS_2_INPUT, stree_address_2)
        self.swipe.swipe_up()
        if city:
            self._clear(self.CITY_INPUT, city)
        assert self._click(self.DONE_BUTTON)
