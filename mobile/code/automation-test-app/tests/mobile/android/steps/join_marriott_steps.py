import time
from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("in join marriott page")
def assert_in_signin_page(driver):
    _page = pages.JoinMarriottPage(driver)
    assert _page.is_in_page()


@when("go to login page on join marriott page")
def go_to_login_page(driver):
    _page = pages.JoinMarriottPage(driver)
    _page.go_to_login_page()


@when("go to country region page on join marriott page")
def go_to_country_region_page(driver):
    _page = pages.JoinMarriottPage(driver)
    _page.click_region()


@when('register a HK account on join marriott page')
def register_a_hk_account(driver):
    signin_page = pages.JoinMarriottPage(driver)
    country_page = pages.CountryRegionPage(driver)
    signin_page.input_last_name()
    signin_page.input_first_name()
    signin_page.click_region()
    country_page.switch_region('中国香港')
    signin_page.input_email()
    signin_page.input_password()
    signin_page.agree_marriott_policy_recommended_option_for_hk()
    signin_page.join()


@then('check marriott policy recommended option displayed on join marriott page')
def check_marriott_policy_recommended_option(driver):
    _page = pages.JoinMarriottPage(driver)
    assert _page.is_marriott_policy_recommended_option_for_cn_display()
