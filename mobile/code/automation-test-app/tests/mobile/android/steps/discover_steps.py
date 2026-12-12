import time
from typing import Literal

from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@when("go to discover page")
def go_to_discover_page(driver):
    pages.NavPage(driver).to_discover()


@given("in discover page")
@then("in discover page")
def in_discover_page(driver):
    assert pages.DiscoverPage(driver).is_in_page()


@then('in discover-inspiration page')
def in_discover_inspiration_page(driver):
    assert pages.DiscoverPage(driver).is_in_inspiration_page()


@then('in discover-points page')
def in_discover_points_page(driver):
    assert pages.DiscoverPage(driver).is_in_points_page()


@then('in discover-brands page')
def in_discover_brands_page(driver):
    assert pages.DiscoverPage(driver).is_in_brands_page()


@then('in discover-daily-poster page')
def in_discover_daily_poster_page(driver):
    assert pages.DiscoverPage(driver).is_in_daily_poster_page()


@then(parse('visual check discover nav image [{status}]'))
def visual_check_discover_nav_image(
        driver, visual_check,
        status: Literal['selected', 'unselected', 'to-top']
):
    _page = pages.NavPage(driver)
    actual = _page.get_discover_image()
    visual_check(f'nav_image_discover_{status}', actual)
