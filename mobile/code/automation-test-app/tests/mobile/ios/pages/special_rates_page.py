from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class SpecialRatesPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "特别房价" OR label == "优惠房价" OR name == "bottomSheetTitle"',
    )
    APPLY_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "完成" OR label == "应用" OR name == "applyButton"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="special rates sheet title")

    def select_rates(self, rate_names: list[str]):
        for rate_name in rate_names:
            rate_name = rate_name.strip()
            if not rate_name:
                continue
            rate_locator = (
                AppiumBy.IOS_PREDICATE,
                f'label == "{rate_name}" OR name == "{rate_name}"',
            )
            assert self.swipe.swipe_to_element(rate_locator, direction="up"), (
                f"Special rate {rate_name} not found"
            )
            assert self.click(rate_locator, name=f"select special rate {rate_name}")

    def apply(self):
        assert self.click(self.APPLY_BUTTON, name="apply special rates")
