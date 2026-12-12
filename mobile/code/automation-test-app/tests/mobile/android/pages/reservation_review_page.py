from typing import Optional, Literal, Dict
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class ReservationReviewPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="浏览预订"]',
    )
    RESERVATION_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[starts-with(@text,"立即预订")]'
    )
    COST_TOTAL_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="住宿总数"]/following-sibling::android.widget.TextView[1]'
    )
    REWARD_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[contains(@text,"您有") and contains(@text,"项奖励符合条件。")]')
    REWARD_FNA_BUTTON = LOCATOR.ANDROID_TEXT('兑换免费住宿')
    GUEST_INFO_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="宾客信息"]/following-sibling::android.widget.Button'
    )
    PAYMENT_INFO_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="付款信息"]/following-sibling::android.widget.Button'
    )
    PREFERENCE_AND_ACCESSIBILITY_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="客房偏好与无障碍设施"]/following-sibling::android.widget.Button'
    )
    CANCELLATION_POLICY_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@text="取消政策"]'
    )
    CANCELLATION_POLICY_DETAIL_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[starts-with(@text,"您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 ")]'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.RESERVATION_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_keys(
            self,
            property_name: Optional[str] = None,
            room_name: Optional[str] = None,
            rate_name: Optional[str] = None,
    ) -> bool:
        try:
            if property_name:
                assert self._wait_until_displayed(
                    self.locator.xpath(f'//android.widget.TextView[@text="{property_name}"]')
                ), f'Not found property name [{property_name}]'
            if room_name:
                assert self._wait_until_displayed(
                    self.locator.xpath(f'//android.widget.TextView[@text="{room_name}"]')
                ), f'Not found room name [{room_name}]'
            if rate_name:
                assert self._wait_until_displayed(
                    self.locator.xpath(f'//android.widget.TextView[@text="{rate_name}"]')
                ), f'Not found rate name [{rate_name}]'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def reservation_confirm(self):
        assert self._click(self.RESERVATION_BUTTON)

    def check_cost_content(self, mode: Literal['cash', 'point', 'cash+point'] = 'cash'):
        if mode == 'cash' or mode == 'cash+point':
            assert self._wait_until_displayed(self.locator.text('服务费'))
            assert self._cost_to_float(self._get_text(LOCATOR.XPATH(
                '//android.widget.TextView[@text="服务费"]/following-sibling::android.widget.TextView[1]'
            ))) > 0, 'serve cost need greater than 0'
        assert self._wait_until_displayed(self.locator.text('税费和费用'))
        assert self._wait_until_displayed(self.locator.text('已包括'))

    def is_display_cancellation_policy(self):
        if self.swipe.swipe_to_element(self.CANCELLATION_POLICY_TEXT):
            assert self._wait_until_displayed(self.CANCELLATION_POLICY_DETAIL_TEXT)
            return True
        return False

    def check_room_count(self, room_count: int = 1) -> None:
        room_count = int(room_count)
        assert room_count >= 1, 'Room count must be greater than 1'
        assert self._wait_until_displayed(LOCATOR.XPATH(
            f'//android.widget.TextView[starts-with(@text,"{room_count}间客房")]'
        )), 'Not found room count text'
        if room_count > 1:
            room_cost_locator = LOCATOR.XPATH(
                f'//android.widget.TextView[@text="每间客房总价（x{room_count}）"]/following-sibling::android.widget.TextView[1]'
            )
            assert self._wait_until_displayed(room_cost_locator), 'Not found room cost'
            room_cost = self._cost_to_float(self._get_text(room_cost_locator))
            room_cost_total_except = room_cost * room_count
            room_cost_total_actual = self._cost_to_float(self._get_text(self.COST_TOTAL_TEXT))
            assert room_cost_total_actual - 0.01 <= room_cost_total_except <= room_cost_total_actual + 0.01, 'Cost is not equal'
        else:
            assert self._wait_until_displayed(self.COST_TOTAL_TEXT), 'Not found Cost total text'

    def get_total_cost(self, mode: Literal['cash', 'point', 'cash+point'] = 'cash') -> Dict[str, float]:
        if not self.swipe.swipe_to_element(self.COST_TOTAL_TEXT, direction='down'):
            raise AssertionError('Not found total cost')
        _text = self._get_text(self.COST_TOTAL_TEXT)
        if mode == 'cash+point':
            _text_list = _text.split('\n')
            return {
                'point': self._cost_to_float(_text_list[0]),
                'cash': self._cost_to_float(_text_list[1]),
            }
        return {mode: self._cost_to_float(_text)}

    def is_reward_displayed(self) -> bool:
        try:
            assert self._wait_until_displayed(self.REWARD_TEXT)
            assert self._wait_until_displayed(self.REWARD_FNA_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not Found Reward [{self.page_name}]: {e}')
            return False

    def use_fna(self):
        self._click(self.REWARD_FNA_BUTTON)
        assert self._wait_until_displayed(self.locator.text('合格奖励'))
        assert self._wait_until_displayed(
            self.locator.text('Free Night Award valued up to 25K pts: Banorte Base Anniversary'))
        self._click(self.locator.text('兑换'))
        assert self._wait_until_displayed(self.locator.text('兑换奖励'))
        assert self._wait_until_displayed(self.locator.text('移除'))
        self._click(LOCATOR.CLASS('android.widget.Button'), name='CTA')

    def is_use_fna(self, night_count):
        try:
            assert self._wait_until_displayed(self.locator.text(f'礼赏'))
            assert self._wait_until_displayed(self.locator.text(f'已使用 {night_count} 晚免费住宿奖励'))
            assert self._wait_until_displayed(self.locator.text(f'已使用奖励'))
            return True
        except AssertionError as e:
            logger.error(f'Not Found Use FNA [{self.page_name}]: {e}')
            return False

    def is_marriott_policy_for_cn_display(self):
        try:
            assert self._wait_until_displayed(self.locator.text('我同意以下所有內容'))
            assert self._wait_until_displayed(self.locator.text('我确认我已满18周岁，我同意万豪集团的《使用条款》，且我同意万豪集团根据《中国大陆隐私声明》处理我的个人信息（包括但不限于以下个人信息处理活动）。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团跨境传输我的个人信息。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团处理我的敏感个人信息。'))
            assert self._wait_until_displayed(self.locator.text('我同意万豪集团向第三方提供我的个人信息。'))
            return True
        except AssertionError as e:
            logger.error(f'Not Found Marriott Policy in [{self.page_name}]: {e}')
            return False

    # --- Guest info ---
    def is_find_guest_info(self) -> bool:
        if self.swipe.swipe_to_element(self.GUEST_INFO_BUTTON):
            return True
        if self.swipe.swipe_to_element(self.GUEST_INFO_BUTTON, direction='down'):
            return True
        return False

    def is_completed_guest_info_input(self) -> bool:
        """
        No input Guest Info -> False
        else -> True
        :return: bool
        """
        if self._wait_until_displayed(self.locator.text('输入宾客信息'), timeout=5):
            return False
        return True

    def go_to_guest_info(self):
        self._click(self.GUEST_INFO_BUTTON, name='Go to Guest Info')

    # --- Payment info ---
    def is_find_payment_info(self) -> bool:
        if self.swipe.swipe_to_element(self.PAYMENT_INFO_BUTTON):
            return True
        if self.swipe.swipe_to_element(self.PAYMENT_INFO_BUTTON, direction='down'):
            return True
        return False

    def is_completed_payment_info_input(self) -> bool:
        """
        No input Payment Info -> False
        else -> True
        :return: bool
        """
        if self._wait_until_displayed(self.locator.text('您尚未储存银行卡信息。 请更新您的银行卡信息。'), timeout=5):
            return False
        return True

    def go_to_payment_info(self):
        self._click(self.PAYMENT_INFO_BUTTON, name='Go to Payment Info')

    # --- Preference & Accessibility ---
    def is_find_preference_and_accessibility(self) -> bool:
        if self.swipe.swipe_to_element(self.PREFERENCE_AND_ACCESSIBILITY_BUTTON):
            return True
        if self.swipe.swipe_to_element(self.PREFERENCE_AND_ACCESSIBILITY_BUTTON, direction='down'):
            return True
        return False

    def go_to_preference_and_accessibility(self):
        self._click(self.PREFERENCE_AND_ACCESSIBILITY_BUTTON, name='Go to Preference and Accessibility')
