from pytest_bdd import given, then, when, parsers
from tests.mobile.ios import pages


@given("in reservation view page")
@then("in reservation view page")
def in_reservation_view_page(driver):
    assert pages.ReservationViewPage(driver).is_in_page()


@then(parsers.parse("in property [{property_name}] reservation view page"))
def in_property_reservation_view_page(driver, property_name):
    view_page = pages.ReservationViewPage(driver)
    assert view_page.is_in_page(), "Reservation view page is not displayed"
    assert view_page.is_in_page_by_keys(property_name)


@when("cancel some rooms on reservation view page")
def cancel_some_rooms_on_reservation_view_page(driver):
    pages.ReservationViewPage(driver).cancel_some_rooms()


@then("cancel some rooms web view is displayed")
def cancel_some_rooms_web_view_is_displayed(driver):
    assert pages.ReservationViewPage(driver).is_cancel_some_rooms_webview_displayed(), (
        "Cancel some rooms web view is not displayed"
    )


@when("cancel reservation on reservation view page")
def cancel_reservation_on_reservation_view_page(driver, context):
    view_page = pages.ReservationViewPage(driver)
    view_page.open_modify_or_cancel_details()
    detail_page = pages.ReservationViewDetailPage(driver)
    assert detail_page.is_in_page()
    assert detail_page.is_in_page_by_keys(context["confirm_number"])
    detail_page.cancel_reservation()


@then("modify reservation option is not displayed")
def modify_reservation_option_is_not_displayed(driver):
    view_page = pages.ReservationViewPage(driver)
    assert not view_page.is_modify_reservation_displayed(), (
        "Modify reservation option should not be displayed for points booking"
    )


@when("tap call hotel on reservation view page")
def tap_call_hotel_on_reservation_view_page(driver):
    pages.ReservationViewPage(driver).tap_call_hotel()


@when("tap get directions on reservation view page")
def tap_get_directions_on_reservation_view_page(driver):
    pages.ReservationViewPage(driver).tap_get_directions()


@then("phone dialer is displayed")
def phone_dialer_is_displayed(driver):
    assert pages.ReservationViewPage(driver).is_phone_dialer_displayed(), (
        "Phone dialer is not displayed after tapping call"
    )


@then("maps navigation is displayed")
def maps_navigation_is_displayed(driver):
    assert pages.ReservationViewPage(driver).is_maps_navigation_displayed(), (
        "Maps navigation is not displayed after tapping get directions"
    )
