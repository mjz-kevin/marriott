import re
import time
from datetime import date
from typing import Optional, List
from appium.webdriver.webelement import WebElement
from appium.webdriver.common.appiumby import AppiumBy
from selenium.common import StaleElementReferenceException, NoSuchElementException
from tests.mobile.common.locator import LOCATOR
from tests.utils.logger import logger
from ._base_pages import BasePages

_STAY_DATE_RE = re.compile(
    r"(?P<sm>\d{1,2})月(?P<sd>\d{1,2})日\s*至\s*(?P<em>\d{1,2})月(?P<ed>\d{1,2})日"
)


class TripsPage(BasePages):
    TITLE = LOCATOR(value='旅程页头')
    CURRENT_TAB = LOCATOR.XPATH(
        '//android.widget.TextView[@text="当前"]'
    )
    PAST_TAB = LOCATOR.XPATH(
        '//android.widget.TextView[@text="过往住宿"]'
    )
    CANCEL_TAB = LOCATOR.XPATH(
        '//android.widget.TextView[@text="已取消"]'
    )
    CHAT_WITH_US_BUTTON = LOCATOR(value='在线客服')
    MORE_TRIPS_BUTTON = LOCATOR(  # 未看到近期的行程？ 旁边的问号按钮
        value='按键'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self, times=1) -> bool:
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.CURRENT_TAB)
            assert self._wait_until_displayed(self.PAST_TAB)
            assert self._wait_until_displayed(self.CURRENT_TAB)
            assert self._wait_until_displayed(self.CHAT_WITH_US_BUTTON)
            return True
        except AssertionError as e:
            if times < 2:
                self.is_in_page(times + 1)
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def deal_with_bottom_sheet(self):
        if self._wait_until_displayed(self.BOTTOM_SHEET, 5):
            close_buttons = [
                self.locator.acc_id('返回'),
                self.locator.acc_id('关闭'),
                self.locator.id('close'),
            ]
            for close_button in close_buttons:
                if self._wait_until_displayed(close_button, timeout=1):
                    self._click(close_button)
                    time.sleep(3)
                    self.deal_with_bottom_sheet()
                    return

            self.action.back()
            time.sleep(3)
            return

    def find_reservations_on_current(self, timeout: int = 30) -> List:
        locator = LOCATOR.XPATH(
            '//android.widget.TextView[starts-with(@text,"确认编号：")]/..'
        )
        _elements = self._find_elements(locator, timeout=timeout)
        return _elements

    def get_confirm_numbers_on_current(self, timeout: int = 10) -> List[str]:
        self._click(self.CURRENT_TAB)
        locator = LOCATOR.XPATH(
            '//android.widget.TextView[starts-with(@text,"确认编号：")]'
        )
        numbers = []
        for el in self._find_elements(locator, timeout=timeout):
            try:
                text = el.text or ""
            except StaleElementReferenceException:
                continue
            if text.startswith("确认编号："):
                number = text.replace("确认编号：", "").strip()
                if number:
                    numbers.append(number)
        return numbers

    @staticmethod
    def _confirm_number_from_card(reservation: WebElement) -> str:
        el = reservation.find_element(
            AppiumBy.XPATH,
            './/android.widget.TextView[starts-with(@text,"确认编号：")]',
        )
        number = (el.text or "").replace("确认编号：", "").strip()
        assert number, "Confirmation Number not found"
        return number

    def is_find_reservation_on_current(self, confirm_number) -> bool:
        self._click(self.CURRENT_TAB)
        locator = self.locator.text(f'确认编号：{confirm_number}')
        return True if self.swipe.swipe_to_element(locator, direction="up") else False

    def is_find_reservation_on_cancel(self, confirm_number) -> bool:
        self._click(self.CANCEL_TAB)
        locator = LOCATOR.XPATH(
            '(//android.widget.TextView[contains(@text,"确认编号")])[1]'
        )
        assert self._wait_until_displayed(locator), 'Not find any reservations'
        locator = self.locator.text(f'确认编号：{confirm_number}')
        return True if self.swipe.swipe_to_element(locator, direction="up") else False

    def select_reservation_on_current(self, confirm_number):
        """
        Pre-condition: self.is_find_reservation_on_current is True
        """
        assert self._click(self.locator.text(f'确认编号：{confirm_number}'), name='Select reservation')

    def select_first_reservation_on_current(self):
        """
        Pre-condition: self.find_reservation is True
        """
        _elements = self.find_reservations_on_current()
        assert _elements, 'Not find any reservations'
        _elements[0].click()
        # assert self._click(_elements[0], name='Select first reservation')

    def select_available_reservation_on_current(self) -> str:
        """
        Pre-condition: self.find_reservation is True
        选择离店日 >= 今天的当前订单，日期文案如：10月20日至11月12日
        Returns:
            选中订单的确认编号
        """
        self._click(self.CURRENT_TAB)
        reservations = self.find_reservations_on_current()
        assert reservations, "Not find any reservations"
        dates_locator = LOCATOR.XPATH(
            './/*[ends-with(@resource-id,"trips_dates_text_view")]',
        )
        today = date.today()
        for reservation in reservations:
            try:
                date_text = reservation.find_element(*dates_locator).text or ""
            except (NoSuchElementException, StaleElementReferenceException):
                continue
            end_date = self._parse_stay_end_date(date_text, today)
            if end_date is not None and end_date >= today:
                confirm_number = self._confirm_number_from_card(reservation)
                assert self._click(reservation, name="Select available reservation")
                return confirm_number
        raise AssertionError("Not find any available reservations")

    @staticmethod
    def _parse_stay_end_date(date_text: str, today: date) -> Optional[date]:
        match = _STAY_DATE_RE.search(date_text)
        if not match:
            return None
        try:
            start = date(today.year, int(match.group("sm")), int(match.group("sd")))
            end = date(today.year, int(match.group("em")), int(match.group("ed")))
        except ValueError:
            return None
        if end < start:
            end = end.replace(year=today.year + 1)
        return end
