from pytest_bdd import given, then, when
from tests.mobile.ios import pages


@given("in trips page")
@then("in trips page")
def in_trips_page(driver):
    pages.TripsPage(driver).switch_to_trips_tab()
    assert pages.TripsPage(driver).is_in_page()


@when("select current reservation in trips page")
def select_current_reservation_in_trips_page(driver, context):
    trips_page = pages.TripsPage(driver)
    confirm_number = context["confirm_number"]
    assert trips_page.is_find_reservation_on_current(confirm_number), (
        f"Not found the reservation {confirm_number}"
    )
    trips_page.select_reservation(confirm_number)


@then("current reservation in trips page")
def current_reservation_in_trips_page(driver, context):
    trips_page = pages.TripsPage(driver)
    trips_page.switch_to_trips_tab()
    confirm_number = context["confirm_number"]
    assert trips_page.is_find_reservation_on_current(confirm_number), (
        f"Not found the reservation {confirm_number}"
    )


@then("current canceled reservation in trips page")
def current_canceled_reservation_in_trips_page(driver, context):
    trips_page = pages.TripsPage(driver)
    trips_page.switch_to_trips_tab()
    assert trips_page.is_find_reservation_on_cancel(context["confirm_number"])
