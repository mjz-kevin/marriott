from pytest_bdd import then
from tests.mobile.ios import pages


@then("the rate details screen is displayed")
def the_rate_details_screen_is_displayed(driver):
    assert pages.RateDetailsPage(driver).is_in_page(), (
        "Rate details screen is not displayed"
    )
