import time
from pytest_bdd import then, parsers, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context, Reservation
from tests.mobile.android import pages


@given("in rate list page")
@then("in rate list page")
def in_rate_list_page(driver):
    assert pages.RateListPage(driver).is_in_page()


@given(parse("in [{property_name}] rate list page"))
@then(parse("in [{property_name}] rate list page"))
def in_property_detail_page_by_name(driver, property_name):
    rate_list_page = pages.RateListPage(driver)
    assert rate_list_page.is_in_page()
    assert rate_list_page.is_in_page_by_name(property_name)


@then("check rate order on rate list page")
def check_rate_order(driver):
    pages.RateListPage(driver).check_rate_order()


@when('select first room and first rate')
@when(parse("select room [{room_name}] and rate [{rate_name}]"))
def select_rate(driver, context: Context, room_name=None, rate_name=None):
    rate_list_page = pages.RateListPage(driver)
    context.reservation.room_name = room_name
    context.reservation.rate_name = rate_name
    rate_list_page.select_rate_one_page(room_name, rate_name)


@when(parse("select special code [{special_code}] rate [{rate_name}]"))
@when(parse("select special code [{special_code}] rate"))
def select_rate_by_special_code(driver, context: Context, special_code, rate_name=None):
    rate_list_page = pages.RateListPage(driver)
    context.search.special_code = special_code
    context.reservation.rate_name = rate_name
    rate_list_page.select_rate_by_special_code(special_code, rate_name)


@then('check guest need to login on rate list')
def check_guest_login(driver):
    _page = pages.RateListPage(driver)
    assert _page.is_guest_to_login_displayed()
