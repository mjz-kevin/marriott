import time
from pytest_bdd import then, given, when, parsers
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from ..pages.property_list_page import PropertyListPage
from ..pages.brand_filter_page import BrandFilterPage


@given(parse("scroll down to find hotel [{property_name}] in property list"))
@when(parse("scroll down to find hotel [{property_name}] in property list"))
def find_hotel_element_in_property_list(driver, property_name):
    property_list_page = PropertyListPage(driver)
    hotel_ele = property_list_page.scroll_down_to_find_hotel(property_name)
    assert hotel_ele, "Failed to find hotel element in property list"


@when(parse("click property name [{property_name}] in property list"))
def click_property_name_in_property_list(driver, property_name):
    property_list_page = PropertyListPage(driver)
    property_list_page.click_hotel_name(property_name)


@when(parse("apply brand filter {brand} on property list"))
def apply_brand_filter_on_property_list(driver, brand):
    property_list_page = PropertyListPage(driver)
    property_list_page.open_filters()
    brand_filter_page = BrandFilterPage(driver)
    assert brand_filter_page.is_in_page(), "Property list filter sheet is not displayed"
    brand_filter_page.select_brand(brand)
    brand_filter_page.apply_filters()
    time.sleep(3)


@then("the brand unavailability message is displayed")
def the_brand_unavailability_message_is_displayed(driver):
    property_list_page = PropertyListPage(driver)
    assert property_list_page.is_brand_unavailability_message_displayed(), (
        "Brand unavailability message is not displayed on property list"
    )


@then("the property list page is displayed")
def the_property_list_page_is_displayed(driver):
    time.sleep(3)
    property_list_page = PropertyListPage(driver)
    assert property_list_page.wait_for_page_load(timeout=25), (
        "Property list page is not displayed"
    )


@then("the first property name is {property_name}")
@then(parsers.parse("the first property name is {property_name}"))
def the_first_property_name_is(driver, property_name):
    property_list_page = PropertyListPage(driver)

    property_name_element = property_list_page.get_property_name(0)
    assert property_name_element is not None, (
        "Failed to get the first property name element"
    )
    assert property_name_element == property_name, (
        f"Expected first property name to be '{property_name}', but got '{property_name_element}'"
    )


@then("the first property state is {property_state}")
@then(parsers.parse("the first property state is {property_state}"))
def the_first_property_state_is(driver, property_state):
    property_list_page = PropertyListPage(driver)

    property_state_element = property_list_page.get_property_state(0)
    assert property_state_element is not None, (
        "Failed to get the first property state element"
    )
    assert property_state_element == property_state, (
        f"Expected first property state to be '{property_state}', but got '{property_state_element}'"
    )


@when("switch property list to map view")
def switch_property_list_to_map_view(driver):
    PropertyListPage(driver).switch_to_map_view()


@then("the first property card is shown on map view")
def the_first_property_card_is_shown_on_map_view(driver):
    property_list_page = PropertyListPage(driver)
    assert property_list_page.is_first_property_card_visible(), (
        "First property card is not shown on map view"
    )


@then("the first property card shows points rate")
def the_first_property_card_shows_points_rate(driver):
    property_list_page = PropertyListPage(driver)
    assert property_list_page.is_points_rate_displayed_on_first_card(), (
        "Points rate is not displayed on the first property card"
    )


@then("the first property card shows no points availability")
def the_first_property_card_shows_no_points_availability(driver):
    property_list_page = PropertyListPage(driver)
    assert property_list_page.is_no_points_availability_on_first_card(), (
        "Expected no points availability messaging on the first property card"
    )


class PropertyListSteps(BaseSteps):
    def __init__(self):
        super().__init__()
