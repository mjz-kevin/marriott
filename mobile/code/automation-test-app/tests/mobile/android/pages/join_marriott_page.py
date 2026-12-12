from faker import Faker
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class JoinMarriottPage(BasePages):
    TITLE = LOCATOR.ANDROID_TEXT('加入万豪旅享家')
    CLOSE_BUTTON = LOCATOR(value='关闭')
    TO_LOGIN_BUTTON = LOCATOR.ANDROID_TEXT('登录')
    JOIN_BUTTON = LOCATOR.ANDROID_TEXT('加入')
    LAST_NAME_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_last_name_edit_text")]')
    FIRST_NAME_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_first_name_edit_text")]')
    REGION_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_country_selection_text_view")]')
    COUNTRY_CODE_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_country_code_selection_text_view")]')
    MOBILE_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_mobile_edit_text")]')
    EMAIL_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_email_edit_text")]')
    PASSWORD_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_password_edit_text")]')
    CONFIRM_PASSWORD_INPUT = LOCATOR.XPATH('//*[ends-with(@resource-id,"join_confirm_password_edit_text")]')
    MATERIAL_TEXT = LOCATOR.XPATH('//*[ends-with(@resource-id,"m_list_switch_view_heading_text_view")]')
    MATERIAL_SWITCH = LOCATOR(value='打开生物识别')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.CLOSE_BUTTON)
            assert self._wait_until_displayed(self.TO_LOGIN_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_login_page(self):
        assert self._click(self.TO_LOGIN_BUTTON)

    def click_region(self):
        assert self._click(self.REGION_INPUT)

    def input_first_name(self, first_name=None):
        if first_name is None:
            first_name = Faker().first_name()
        logger.debug(f'input_first_name: {first_name}')
        assert self._input_text(self.FIRST_NAME_INPUT, first_name)

    def input_last_name(self, last_name=None):
        if last_name is None:
            last_name = Faker().last_name()
        logger.debug(f'input_last_name: {last_name}')
        assert self._input_text(self.LAST_NAME_INPUT, last_name)

    def input_email(self, email=None):
        if email is None:
            email = Faker().email(safe=False, domain='marriott.com')
        logger.debug(f'input_email: {email}')
        assert self._input_text(self.EMAIL_INPUT, email)

    def input_password(self, password='Marriott123'):
        self.swipe.swipe_up()
        assert self._input_text(self.PASSWORD_INPUT, password)
        assert self._input_text(self.CONFIRM_PASSWORD_INPUT, password)

    def is_marriott_policy_for_cn_display(self):
        try:
            assert self._wait_until_displayed(self.locator.text('我同意以下所有內容'))
            assert self._wait_until_displayed(self.locator.text(
                '我确认我已满18周岁，我同意万豪集团的《使用条款》，且我同意万豪集团根据《中国大陆隐私声明》处理我的个人信息（包括但不限于以下个人信息处理活动）。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团跨境传输我的个人信息。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团处理我的敏感个人信息。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团向第三方提供我的个人信息。'))
            return True
        except AssertionError as e:
            logger.error(f'Not Found Marriott Policy in [{self.page_name}]: {e}')
            return False

    def is_marriott_policy_recommended_option_for_cn_display(self):
        try:
            checkbox_view1 = LOCATOR.ANDROID_TEXT('我同意接收万豪集团提供的账户更新、计划资讯和优惠信息。')
            checkbox_view2 = LOCATOR.ANDROID_TEXT(
                '我同意万豪集团出于营销目的向受权许可方（详见《中国大陆隐私声明》）提供我的个人信息。')
            assert self._wait_until_displayed(checkbox_view1)
            assert self._wait_until_displayed(checkbox_view2)
            checkbox1 = checkbox_view1.join('/following-sibling::android.widget.CheckBox')
            checkbox2 = checkbox_view2.join('/following-sibling::android.widget.CheckBox')
            assert self._get_attribute(checkbox1, attribute='checked') == 'false'
            assert self._get_attribute(checkbox2, attribute='checked') == 'false'
            return True
        except AssertionError as e:
            logger.error(f'Not Found Marriott Policy in [{self.page_name}]: {e}')
            return False

    def agree_marriott_policy_recommended_option_for_hk(self):
        checkbox_view1 = LOCATOR.ANDROID_TEXT('我同意接收万豪集团提供的账户更新、计划资讯和优惠信息。')
        checkbox_view2 = LOCATOR.ANDROID_TEXT('我同意万豪集团出于营销目的向受权许可方（详见《隐私声明》）提供我的个人信息。')
        assert self._wait_until_displayed(checkbox_view1)
        assert self._wait_until_displayed(checkbox_view2)
        assert self._click(checkbox_view1.join('/following-sibling::android.widget.CheckBox'))
        assert self._click(checkbox_view2.join('/following-sibling::android.widget.CheckBox'))

    def join(self):
        assert self._click(self.JOIN_BUTTON)
