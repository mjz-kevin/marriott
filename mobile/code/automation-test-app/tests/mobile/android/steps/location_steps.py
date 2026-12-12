from pytest_bdd import given, when, then
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("in location page")
def assert_in_location_page(driver):
    _page = pages.LocationPage(driver)
    assert _page.is_in_page()


@when('swipe to city pick list view on location page')
def swipe_to_city_pick_list_on_location_page(driver):
    _page = pages.LocationPage(driver)
    _page.swipe_to_city_pick_list_dialog()


@then('check city pick list on location page')
@then(parse('check city pick list cities=[{cities}] on location page'))
@then(parse('check city pick list city=[{city}] on location page'))
def check_city_pick_list_dialog_on_location_page(driver, cities=None, city=None):
    _page = pages.LocationPage(driver)
    check_data = None
    if cities:
        cities = [i.strip() for i in cities.split(',')]
        check_data = _page.group_by_first_letter(*cities)
    if city:
        check_data = _page.group_by_first_letter(city)
    _page.check_city_pick_list_dialog(check_data)


@then('check city not in city pick list on location page')
@then(parse('check cities=[{cities}] not in city pick list on location page'))
@then(parse('check city=[{city}] not in city pick list on location page'))
def check_not_in_city_pick_list_dialog_on_location_page(driver, cities=None, city=None):
    _page = pages.LocationPage(driver)
    check_data = None
    if cities:
        cities = [i.strip() for i in cities.split(',')]
        check_data = _page.group_by_first_letter(*cities)
    if city:
        check_data = _page.group_by_first_letter(city)
    _page.check_city_not_in_city_pick_list(check_data)
