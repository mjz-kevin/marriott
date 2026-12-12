from pytest_bdd import given, then, when
from pytest_bdd.parsers import parse
from tests.mobile.ios import pages


@given("in property detail page")
@then("in property detail page")
def in_property_detail_page(driver):
    assert pages.PropertyDetailPage(driver).is_in_page()


@given(parse("in property [{property_name}] detail page"))
@then(parse("in property [{property_name}] detail page"))
def in_property_detail_page_by_name(driver, property_name):
    property_detail_page = pages.PropertyDetailPage(driver)
    assert property_detail_page.is_in_page()
    assert property_detail_page.is_in_page_by_name(property_name)


@when("go to rate list page")
def go_to_rate_list_page(driver):
    pages.PropertyDetailPage(driver).go_to_rate_list_page()
