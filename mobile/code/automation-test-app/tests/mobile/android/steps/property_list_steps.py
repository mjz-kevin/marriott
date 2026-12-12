import time
from pytest_bdd import then, parsers, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("the property list page is displayed")
def the_property_list_page_is_displayed(driver):
    time.sleep(10)  # wait for page to load
    property_list_page = pages.PropertyListPage(driver)
    assert property_list_page.is_in_page(), (
        "Property list page is not displayed"
    )


@then(parse("the first property name is [{property_name}]"))
def the_first_property_name_is(driver, property_name):
    property_list_page = pages.PropertyListPage(driver)
    property_name_element = property_list_page.get_property_name(0)
    assert property_name_element is not None, "Failed to get the first property name element"
    assert property_name_element == property_name, (
        f"Expected first property name to be '{property_name}', but got '{property_name_element}'"
    )


@then(parse("the first property name contain [{property_name}]"))
def the_first_property_name_contain(driver, property_name):
    property_list_page = pages.PropertyListPage(driver)
    property_name_element = property_list_page.get_property_name(0)
    assert property_name_element is not None, "Failed to get the first property name element"
    assert property_name in property_name_element, (
        f"Expected first property name to be '{property_name}', but got '{property_name_element}'"
    )


@given(parse("scroll down to find hotel [{property_name}] on property list page"))
@when(parse("scroll down to find hotel [{property_name}] on property list page"))
def find_hotel_element_in_property_list(driver, property_name):
    property_list_page = pages.PropertyListPage(driver)
    hotel_ele = property_list_page.scroll_down_to_find_hotel(property_name)
    assert hotel_ele, 'Failed to find hotel element on property list page'


@when('click first property on property list page')
@when(parse("click property name [{property_name}] on property list page"))
def click_property_name_in_property_list(driver, property_name=None):
    property_list_page = pages.PropertyListPage(driver)
    property_list_page.click_hotel_name(property_name)


@then('check hotel rate has point and cash model')
def check_hotel_rate_has_point_and_cash_model(driver):
    pages.PropertyListPage(driver).check_have_cash_and_point()


@when(parse('choose band [{brand}] on property list page'))
def choose_band_on_property_list_page(driver, brand):
    page = pages.PropertyListPage(driver)
    page.go_to_filter_page()
    filter_page = pages.PropertyFilterPage(driver)
    filter_page.expand_brand()
    filter_page.select_brand(brand)
    filter_page.done()


@then('no available room on property list page')
def no_available_room_on_property_list_page(driver):
    page = pages.PropertyListPage(driver)
    page.check_no_available_room_display()
    page.check_unavailable_brand_display()


@then('has special code on property list page')
def has_special_code_on_property_list_page(driver):
    page = pages.PropertyListPage(driver)
    assert page.is_special_code_display()


@when('scroll down to map view on property list page')
def scroll_down_to_map_view_on_property_list_page(driver):
    page = pages.PropertyListPage(driver)
    page.go_to_map_view_by_scroll_down()


@then('in map view on property list page')
def in_map_view_on_property_list_page(driver):
    page = pages.PropertyListPage(driver)
    assert page.is_in_map_view()


@then(parse('property [{property_name}] in map view on property list page'))
def property_in_map_view_on_property_list_page(driver, property_name):
    page = pages.PropertyListPage(driver)
    assert page.is_property_in_map_view(property_name)


@then(parse("visual check property card on property list page by name [{property_name}]"))
def visual_check_on_property_list_page_by_name(driver, visual_check, property_name):
    _page = pages.PropertyListPage(driver)
    actual = _page.get_property_card_image_by_name(property_name)
    visual_check(f'property_list_property_card_image_by_name_{property_name}', actual)


@then("visual check property card first result on property list page")
def visual_check_first_result(driver, visual_check):
    _page = pages.PropertyListPage(driver)
    property_name = _page.get_property_name(0)
    actual = _page.get_property_card_image_by_name(property_name)
    visual_check(f'property_list_property_card_image_by_name_{property_name}', actual)
