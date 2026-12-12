import time
from pytest_bdd import given, then, when, parsers
from .base_steps import BaseSteps
from ..pages.home_page import HomePage
from ..pages.location_page import LocationPage


@given("find hotel and take a screenshot")
def find_hotel_and_take_a_screenshot(driver):
    home = HomePage(driver)
    home.click_find_hotel_button()

    time.sleep(5)
    BaseSteps.take_screenshot(driver)


@given("guest click find hotel button")
def guest_click_find_hotel_button(driver):
    home = HomePage(driver)
    home.click_find_hotel_button()


@given("{user_type} user click find hotel button")
@given(parsers.parse("{user_type} user click find hotel button"))
def user_click_find_hotel_button(driver, user_type):
    home = HomePage(driver)
    home.click_find_hotel_button()


@given("in home page")
def in_home_page(driver):
    home = HomePage(driver)
    home.switch_to_tab("home")
    assert home.is_in_page(), "Home page is not displayed"


@when(parsers.parse("select special rates {rates} on home page"))
def select_special_rates_on_home_page(driver, rates):
    rate_names = [name.strip() for name in rates.split(",")]
    HomePage(driver).select_special_rates(rate_names)


@when(parsers.parse("set number of rooms to {room_count:d}"))
def set_number_of_rooms(driver, room_count):
    home = HomePage(driver)
    home.set_number_of_rooms(room_count)


@when("enable flexible dates search on home page")
def enable_flexible_dates_search_on_home_page(driver):
    HomePage(driver).enable_flexible_dates_search()


@when(parsers.parse("select specific search dates starting in {offset:d} days for {nights:d} night(s)"))
def select_specific_search_dates_on_home_page(driver, offset, nights):
    HomePage(driver).select_specific_search_dates(offset, nights=nights)


@when("open location picker on home page")
def open_location_picker_on_home_page(driver):
    HomePage(driver).click_location()


@then("china city pick list dialog is displayed")
def china_city_pick_list_dialog_is_displayed(driver):
    location_page = LocationPage(driver)
    assert location_page.is_china_city_pick_list_displayed(), (
        "China city pick list dialog is not displayed"
    )


@when(parsers.parse("find hotel by location={location}"))
def find_hotel_by_location(driver, location):
    home = HomePage(driver)
    home.click_location()
    location_page = LocationPage(driver)
    assert location_page.is_in_page(), "Location page is not displayed"
    location_page.switch_location_in_poplar_destinations(location)
    home.click_find_hotel_button()
    time.sleep(5)


@when(parsers.parse("find hotel by searching city {city} in location field"))
def find_hotel_by_searching_city_in_location_field(driver, city):
    home = HomePage(driver)
    home.click_location()
    location_page = LocationPage(driver)
    assert location_page.is_in_page(), "Location page is not displayed"
    location_page.search_and_select_city(city)
    home.click_find_hotel_button()
    time.sleep(5)


@then("the find hotel button is displayed")
def the_find_hotel_button_is_displayed(driver):
    home = HomePage(driver)
    assert home.is_element_displayed(
        home.FIND_HOTEL_BUTTON, timeout=15, name="check Find Hotel Button"
    ), "Find hotel button is not displayed on home page"


@then("the shop hotel transit UI is displayed")
def the_shop_hotel_transit_ui_is_displayed(driver):
    home = HomePage(driver)
    assert home.is_shop_hotel_transit_ui_displayed(), (
        "Shop hotel transit UI is not displayed on home page"
    )


@then("the silver elite tier is displayed")
def the_silver_elite_tier_is_displayed(driver):
    home = HomePage(driver)
    assert home.is_silver_elite_tier_displayed(), (
        "Silver elite tier is not displayed on home page"
    )


class HomeSteps(BaseSteps):
    def __init__(self):
        super().__init__()
