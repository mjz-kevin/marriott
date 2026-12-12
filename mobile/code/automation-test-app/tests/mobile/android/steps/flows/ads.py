from pytest_bdd import given
from tests.mobile.android import pages
from tests.mobile.android.steps.common_step import reopen_marriott_app
from tests.mobile.android.utils.generate_context import Context
from tests.utils.logger import logger


@given('ensure has ads')
def ensure_has_ads(driver, context: Context):
    home = pages.HomePage(driver)

    def ads_display(driver):
        times = 0
        while times < 30:
            if pages.LandingPage(driver).is_ads_displayed(timeout=1):
                return True
            if home._wait_until_displayed(home.FIND_HOTEL_BUTTON, timeout=1):
                return False
            home.deal_with_bottom_sheet(timeout=1)
            times += 1
        return False

    assert home.is_in_page()
    for _ in range(10):
        reopen_marriott_app(driver)
        if ads_display(driver):
            logger.info('ADS already displayed')
            return
    raise AssertionError('No ads displayed')
