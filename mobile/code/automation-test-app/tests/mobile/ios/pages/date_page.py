from datetime import date, timedelta

from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class DatePage(BasePages):
    SHEET_TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "日期" OR name == "datePickerTitle"',
    )
    FLEXIBLE_DATES_TOGGLE = (
        AppiumBy.IOS_PREDICATE,
        'name == "flexibleDatesSwitch" OR label CONTAINS "灵活日期"',
    )
    DONE_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "完成" OR name == "doneButton" OR label == "应用"',
    )
    NEXT_MONTH_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'name == "nextMonthButton" OR label == "下个月"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(
            self.SHEET_TITLE, timeout=10, name="date picker title"
        ) or self.is_element_displayed(
            self.DONE_BUTTON, timeout=5, name="date picker done"
        )

    def enable_flexible_dates(self):
        if self.is_element_displayed(
            self.FLEXIBLE_DATES_TOGGLE, timeout=8, name="flexible dates toggle"
        ):
            assert self.click(
                self.FLEXIBLE_DATES_TOGGLE, name="enable flexible dates"
            )

    def _tap_calendar_day(self, day: int):
        day_str = str(day)
        locator = (
            AppiumBy.IOS_PREDICATE,
            f'type == "XCUIElementTypeStaticText" AND (label == "{day_str}" OR name == "{day_str}")',
        )
        assert self.swipe.swipe_to_element(locator, direction="up"), (
            f"Calendar day {day_str} not found"
        )
        assert self.click(locator, name=f"select calendar day {day_str}")

    def select_stay_starting_in_days(self, start_offset_days: int, nights: int = 1):
        start = date.today() + timedelta(days=start_offset_days)
        end = start + timedelta(days=nights)
        for target in (start, end):
            if target.day < 20:
                self._tap_calendar_day(target.day)
            else:
                if self.is_element_displayed(
                    self.NEXT_MONTH_BUTTON, timeout=3, name="next month"
                ):
                    self.click(self.NEXT_MONTH_BUTTON, name="next month on calendar")
                self._tap_calendar_day(target.day)

    def apply(self):
        assert self.click(self.DONE_BUTTON, name="apply date selection")
