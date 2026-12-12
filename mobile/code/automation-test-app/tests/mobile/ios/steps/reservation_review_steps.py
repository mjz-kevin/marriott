from pytest_bdd import given, then, when
from pytest_bdd.parsers import parse
from tests.mobile.ios import pages


@given("in reservation review page")
@then("in reservation review page")
def in_reservation_review_page(driver):
    assert pages.ReservationReviewPage(driver).is_in_page()


@given(parse("in property [{property_name}] room [{room_name}] reservation review page"))
@then(parse("in property [{property_name}] room [{room_name}] reservation review page"))
def in_property_review_page(driver, context, property_name, room_name):
    page = pages.ReservationReviewPage(driver)
    assert page.is_in_page()
    assert page.is_in_page_by_keys(property_name, room_name)
    context["confirm_number"] = page.get_confirmation_number()


@when("reservation review done")
def reservation_review_done(driver):
    pages.ReservationReviewPage(driver).done()
