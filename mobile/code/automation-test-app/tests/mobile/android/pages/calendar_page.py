from typing import Optional
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR
from datetime import date


class CalendarPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('bottomSheetTitle')
    CLOSE_BUTTON = LOCATOR.ANDROID_ID('close')
    CHECK_IN_DATE_TEXT = LOCATOR.ANDROID_ID('checkInDate')
    CHECK_OUT_DATE_TEXT = LOCATOR.ANDROID_ID('checkOutDate')
    FLEXIBLE_CHECKBOX = LOCATOR.ANDROID_ID('checkbox')
    CTA_BUTTON = LOCATOR.ANDROID_ID('calenderPrimaryButton')

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '日期'
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_display_price(self):
        elements = self._find_elements(self.locator.xpath('//android.widget.TextView[starts-with(@text,"¥")]'))
        if not elements:
            return False
        for element in elements:
            if self._cost_to_float(element.text) > 0:
                continue
            return False
        return True

    def switch_flexible(self, select=True):
        cur = self._get_attribute(self.FLEXIBLE_CHECKBOX, attribute='checked') == 'true'
        if cur == select:
            logger.info(f'Flexible do not need switch, current value is {cur}')
            return
        self._click(self.FLEXIBLE_CHECKBOX)
        res = self._get_attribute(self.FLEXIBLE_CHECKBOX, attribute='checked') == 'true'
        assert res == select, 'Flexible switch failed'
        self._click(self.CTA_BUTTON)

    def select_date(self, start: Optional[date] = None, end: Optional[date] = None):
        if start:
            self._select_single_date(start)
        if end:
            self._select_single_date(end)
        if self._wait_until_displayed(self.CTA_BUTTON, timeout=5):
            self._click(self.CTA_BUTTON)
            return
        assert self._click(self.locator.xpath('//android.widget.Button'))

    def _select_single_date(self, target: date):
        """滚动日历到目标月份，并点击对应日期格子。"""
        month_str = f"{target.year}年{target.month}月"
        day_str = str(target.day)

        # 月份标题 locator
        month_title_loc = self.locator.xpath(
            f'//android.widget.TextView[@resource-id="monthTitle" and @text="{month_str}"]'
        )
        # 日历滚动容器
        calendar_scroll_loc = self.locator.xpath(
            '//android.view.View[@scrollable="true"]'
        )

        # 滚动直到目标月份标题出现（最多滚动 24 次，覆盖约 2 年）
        for _ in range(24):
            if self._wait_until_displayed(month_title_loc, timeout=5):
                break
            if date.year == target.year and date.month == target.month:
                self.swipe.swipe_down()
            else:
                self.swipe.swipe_up()
        else:
            raise AssertionError(f"找不到月份：{month_str}")

        # 在该月份标题之后，找到含目标日期数字的可点击格子
        # following-sibling 中第一个子 TextView 文本等于 day_str 的 View
        day_loc = self.locator.xpath(
            f'//android.widget.TextView[@resource-id="monthTitle" and @text="{month_str}"]'
            f'/following-sibling::android.view.View'
            f'[.//android.widget.TextView[@text="{day_str}"]][1]'
        )
        self._click(day_loc)
