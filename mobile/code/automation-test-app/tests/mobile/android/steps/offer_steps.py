from pytest_bdd import given, when, then
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("in offer page")
def assert_in_offer_page(driver):
    _page = pages.OfferDetailPage(driver)
    assert _page.is_in_page()
