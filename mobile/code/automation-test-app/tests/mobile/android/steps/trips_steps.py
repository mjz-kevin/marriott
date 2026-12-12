import time
from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@when("go to trips page")
@given("in trips page")
def go_to_trips_page(driver):
    _page = pages.TripsPage(driver)
    if not _page.is_in_page(times=2):
        pages.NavPage(driver).to_trips()
        assert _page.is_in_page()


@then("in trips page")
def assert_in_trips_page(driver):
    trips = pages.TripsPage(driver)
    assert trips.is_in_page()


@when("find reservation in trips page")
@then("current reservation in trips page")
def current_reservation_in_trips_page(driver, context:Context):
    _page = pages.TripsPage(driver)
    _number = context.reservation.confirm_number
    assert _page.is_in_page()
    assert _page.is_find_reservation_on_current(_number), f'Not found the reservation {_number}'


@then("current canceled reservation in trips page")
def current_canceled_reservation_in_trips_page(driver, context:Context):
    _page = pages.TripsPage(driver)
    _page.is_find_reservation_on_cancel(context.reservation.confirm_number)


@when("select current reservation in trips page")
def select_current_reservation_in_trips_page(driver, context:Context):
    _page = pages.TripsPage(driver)
    _page.select_reservation_on_current(context.reservation.confirm_number)


@when("select first reservation in trips page")
def select_first_reservation_in_trips_page(driver, context:Context):
    _page = pages.TripsPage(driver)
    _page.select_first_reservation_on_current()
