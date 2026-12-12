import time
from pytest_bdd import given, then, when
from pytest_bdd.parsers import parse
from tests.mobile.ios import pages


@given("in reservation confirm page")
@then("in reservation confirm page")
def in_reservation_confirm_page(driver):
    assert pages.ReservationConfirmPage(driver).is_in_page()


@given(
    parse(
        "in property [{property_name}] room [{room_name}] rate [{rate_name}] reservation confirm page"
    )
)
@then(
    parse(
        "in property [{property_name}] room [{room_name}] rate [{rate_name}] reservation confirm page"
    )
)
def in_property_reservation_confirm_page(driver, property_name, room_name, rate_name):
    page = pages.ReservationConfirmPage(driver)
    assert page.is_in_page()
    assert page.is_in_page_by_keys(property_name, room_name, rate_name)


@when("open rate details on reservation confirm page")
def open_rate_details_on_reservation_confirm_page(driver):
    pages.ReservationConfirmPage(driver).open_rate_details()


@when("apply FNA on reservation confirm page")
def apply_fna_on_reservation_confirm_page(driver):
    pages.ReservationConfirmPage(driver).apply_first_eligible_fna()


@then("cash and points summary is displayed on reservation confirm page")
def cash_and_points_summary_on_reservation_confirm_page(driver):
    assert pages.ReservationConfirmPage(driver).is_cash_and_points_summary_displayed(), (
        "Cash and points summary is not displayed on reservation confirm page"
    )


@then("FNA is applied on reservation confirm page")
def fna_is_applied_on_reservation_confirm_page(driver):
    assert pages.ReservationConfirmPage(driver).is_fna_applied_in_summary(), (
        "FNA is not applied on reservation confirm page"
    )


@when("reservation confirm")
def reservation_confirm(driver):
    pages.ReservationConfirmPage(driver).reservation_confirm()
    time.sleep(5)


@then("address line and city are marked optional on reservation confirm page")
def address_line_and_city_optional_on_confirm(driver):
    page = pages.ReservationConfirmPage(driver)
    assert page.is_address_line_marked_optional(), (
        "Address line 1 is not marked optional on reservation confirm page"
    )
    assert page.is_city_marked_optional(), (
        "City is not marked optional on reservation confirm page"
    )


@then("cn consent is displayed on reservation confirm page")
def cn_consent_on_reservation_confirm_page(driver):
    assert pages.ReservationConfirmPage(driver).is_cn_consent_displayed(), (
        "CN consent section is not displayed on reservation confirm page"
    )


@then(
    "guaranteed and non-guaranteed preferences are displayed on reservation confirm page"
)
def guaranteed_and_non_guaranteed_preferences_on_confirm(driver):
    page = pages.ReservationConfirmPage(driver)
    assert page.is_guaranteed_preference_displayed(), (
        "Guaranteed preference is not displayed on review reservation screen"
    )
    assert page.is_non_guaranteed_preference_displayed(), (
        "Non-guaranteed preference is not displayed on review reservation screen"
    )
