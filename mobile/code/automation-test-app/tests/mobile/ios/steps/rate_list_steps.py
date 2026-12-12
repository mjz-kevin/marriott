from pytest_bdd import given, then, when
from pytest_bdd.parsers import parse
from tests.mobile.ios import pages


@given("in rate list page")
@then("in rate list page")
def in_rate_list_page(driver):
    assert pages.RateListPage(driver).is_in_page()


@given(parse("in [{property_name}] rate list page"))
@then(parse("in [{property_name}] rate list page"))
def in_property_rate_list_page(driver, property_name):
    rate_list_page = pages.RateListPage(driver)
    assert rate_list_page.is_in_page()
    assert rate_list_page.is_in_page_by_name(property_name)


@when(parse("select room [{room_name}] and rate [{rate_name}]"))
def select_rate(driver, room_name, rate_name):
    pages.RateListPage(driver).select_rate(room_name, rate_name)


@when(parse("select room [{room_name}] and points rate [{rate_name}]"))
def select_room_and_points_rate(driver, room_name, rate_name):
    pages.RateListPage(driver).select_points_rate(room_name, rate_name)


@when(parse("select room [{room_name}] and cash and points rate [{rate_name}]"))
def select_room_and_cash_and_points_rate(driver, room_name, rate_name):
    pages.RateListPage(driver).select_cash_and_points_rate(room_name, rate_name)


@when(parse("select room [{room_name}] and point savers rate [{rate_name}]"))
def select_room_and_point_savers_rate(driver, room_name, rate_name):
    pages.RateListPage(driver).select_point_savers_rate(room_name, rate_name)


@when(parse("select room [{room_name}] and rate [{rate_name}] for {room_count:d} rooms"))
def select_rate_for_multi_room(driver, room_name, rate_name, room_count):
    pages.RateListPage(driver).select_rates_for_multi_room(
        room_name, rate_name, room_count
    )
