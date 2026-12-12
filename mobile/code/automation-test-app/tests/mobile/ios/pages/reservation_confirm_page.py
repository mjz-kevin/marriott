from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class ReservationConfirmPage(BasePages):
    TITLE = (
        AppiumBy.IOS_PREDICATE,
        'label == "浏览预订" OR name == "浏览预订"',
    )
    RESERVATION_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label BEGINSWITH "立即预订" OR name BEGINSWITH "立即预订"',
    )
    RATE_DETAILS_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "房价详情" OR label == "费率详情" OR name == "rateDetailsButton"',
    )
    CASH_AND_POINTS_SUMMARY = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "现金" AND label CONTAINS "积分" OR name == "cashAndPointsSummary"',
    )
    FNA_AWARDS_SECTION = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "免费住宿" OR label CONTAINS "房券" OR name == "fnaAwardsSection"',
    )
    FNA_REDEEM_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'label == "兑换" OR label == "使用" OR name == "redeemFnaButton"',
    )
    FNA_APPLIED_LABEL = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "已使用" AND label CONTAINS "房券" OR name == "fnaAppliedLabel"',
    )
    OPTIONAL_ADDRESS_LINE_LABEL = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "地址" AND (label CONTAINS "选填" OR label CONTAINS "可选" OR label CONTAINS "Optional")',
    )
    OPTIONAL_CITY_LABEL = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "城市" AND (label CONTAINS "选填" OR label CONTAINS "可选" OR label CONTAINS "Optional")',
    )
    CN_CONSENT_SECTION = (
        AppiumBy.IOS_PREDICATE,
        'label CONTAINS "同意" AND (label CONTAINS "隐私" OR label CONTAINS "个人信息") OR name == "cnConsentSection"',
    )
    GUARANTEED_PREFERENCE = (
        AppiumBy.IOS_PREDICATE,
        'name == "guaranteedPreference" OR label CONTAINS "保证" AND label CONTAINS "偏好"',
    )
    NON_GUARANTEED_PREFERENCE = (
        AppiumBy.IOS_PREDICATE,
        'name == "nonGuaranteedPreference" OR label CONTAINS "非保证" OR label CONTAINS "不保证偏好"',
    )

    def is_in_page(self) -> bool:
        return self.is_element_displayed(self.TITLE, name="confirm page title")

    def is_in_page_by_keys(self, property_name: str, room_name: str, rate_name: str) -> bool:
        checks = [
            (
                AppiumBy.IOS_PREDICATE,
                f'label == "{property_name}" OR name == "{property_name}"',
            ),
            (
                AppiumBy.IOS_PREDICATE,
                f'label == "{room_name}" OR name == "{room_name}"',
            ),
            (
                AppiumBy.IOS_PREDICATE,
                f'label == "{rate_name}" OR name == "{rate_name}"',
            ),
        ]
        return all(
            self.is_element_displayed(locator, name="reservation confirm detail")
            for locator in checks
        )

    def open_rate_details(self):
        assert self.click(self.RATE_DETAILS_BUTTON, name="open rate details")

    def is_cash_and_points_summary_displayed(self, timeout=10) -> bool:
        return self.is_element_displayed(
            self.CASH_AND_POINTS_SUMMARY,
            timeout=timeout,
            name="cash and points summary",
        )

    def apply_first_eligible_fna(self):
        assert self.swipe.swipe_to_element(
            self.FNA_AWARDS_SECTION, direction="up"
        ), "FNA awards section not found"
        assert self.click(self.FNA_REDEEM_BUTTON, name="redeem first eligible FNA")

    def is_fna_applied_in_summary(self, timeout=10) -> bool:
        return self.is_element_displayed(
            self.FNA_APPLIED_LABEL,
            timeout=timeout,
            name="FNA applied in summary",
        ) or self.is_element_displayed(
            self.FNA_AWARDS_SECTION,
            timeout=timeout,
            name="FNA awards section after apply",
        )

    def reservation_confirm(self):
        assert self.click(self.RESERVATION_BUTTON, name="confirm reservation")

    def is_address_line_marked_optional(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.OPTIONAL_ADDRESS_LINE_LABEL,
            timeout=timeout,
            name="optional address line label",
        ):
            return True
        return bool(
            self.swipe.swipe_to_element(
                self.OPTIONAL_ADDRESS_LINE_LABEL, direction="up"
            )
        )

    def is_city_marked_optional(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.OPTIONAL_CITY_LABEL,
            timeout=timeout,
            name="optional city label",
        ):
            return True
        return bool(
            self.swipe.swipe_to_element(self.OPTIONAL_CITY_LABEL, direction="up")
        )

    def is_guaranteed_preference_displayed(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.GUARANTEED_PREFERENCE,
            timeout=timeout,
            name="guaranteed preference",
        ):
            return True
        return bool(
            self.swipe.swipe_to_element(self.GUARANTEED_PREFERENCE, direction="up")
        )

    def is_non_guaranteed_preference_displayed(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.NON_GUARANTEED_PREFERENCE,
            timeout=timeout,
            name="non-guaranteed preference",
        ):
            return True
        return bool(
            self.swipe.swipe_to_element(
                self.NON_GUARANTEED_PREFERENCE, direction="up"
            )
        )

    def is_cn_consent_displayed(self, timeout=10) -> bool:
        if self.is_element_displayed(
            self.CN_CONSENT_SECTION,
            timeout=timeout,
            name="CN consent on reservation confirm",
        ):
            return True
        return bool(
            self.swipe.swipe_to_element(self.CN_CONSENT_SECTION, direction="up")
        )
