from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class BrandFilterPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "筛选" OR label == "筛选条件" OR name == "bottomSheetTitle"',
    )
    APPLY_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "显示结果" OR label == "应用" OR name == "applyFilterButton"',
    )
    BRANDS_SECTION = (
        AppiumBy.IOS_PREDICATE,
        'label == "品牌" OR name == "brandsSectionTitle"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="filter sheet title")

    def select_brand(self, brand_name: str):
        brand_locator = (
            AppiumBy.IOS_PREDICATE,
            f'label == "{brand_name}" OR name == "{brand_name}"',
        )
        if not self.is_element_displayed(
            self.BRANDS_SECTION, timeout=5, name="brands section"
        ):
            self.swipe.swipe_to_element(self.BRANDS_SECTION, direction="up")
        assert self.swipe.swipe_to_element(brand_locator, direction="up"), (
            f"Brand {brand_name} not found in filter sheet"
        )
        assert self.click(brand_locator, name=f"select brand {brand_name}")

    def apply_filters(self):
        assert self.click(self.APPLY_BUTTON, name="apply brand filters")
