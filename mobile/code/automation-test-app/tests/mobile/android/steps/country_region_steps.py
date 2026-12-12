from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android import pages


@then("in country region page")
def in_country_region_page(driver):
    _page = pages.CountryRegionPage(driver)
    assert _page.is_in_page()


@then("visual check country region page")
@then(parse("visual check [{country}] country region page"))
def visual_check_country_region_page(driver, visual_check, country='中国'):
    _page = pages.CountryRegionPage(driver)
    if country == '中国':
        actual = _page.get_china_image()
    else:
        actual = _page.get_image()
    visual_check(f'country_region_{country}', actual)
