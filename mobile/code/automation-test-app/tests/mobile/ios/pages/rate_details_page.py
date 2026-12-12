from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class RateDetailsPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "房价详情" OR label == "费率详情" OR name == "rateDetailsTitle"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="rate details title")
