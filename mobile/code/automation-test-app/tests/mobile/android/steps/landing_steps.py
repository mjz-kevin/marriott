from typing import Literal
from pytest_bdd import given, then, when
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
from pytest_bdd.parsers import parse


@given("display privacy policy on landing page")
@then("in privacy policy on landing page")
def display_privacy_policy_on_landing_page(driver):
    page = pages.LandingPage(driver)
    assert page.is_in_privacy_policy()


@given("disagree privacy policy on landing page")
@when("disagree privacy policy on landing page")
@then("disagree privacy policy on landing page")
def disagree_privacy_policy_on_landing_page(driver):
    page = pages.LandingPage(driver)
    page.disagree_privacy_policy()


@given("agree privacy policy on landing page")
@when("agree privacy policy on landing page")
def agree_privacy_policy_on_landing_page(driver):
    page = pages.LandingPage(driver)
    page.agree_privacy_policy()


@then('check in disagree privacy policy double confirm on landing page')
def check_in_disagree_privacy_policy_double_confirm(driver):
    page = pages.LandingPage(driver)
    assert page.is_in_disagree_privacy_policy_double_confirm()


@when('agree privacy policy in double confirm on landing page')
def agree_privacy_policy_in_double_confirm_on_landing_page(driver):
    page = pages.LandingPage(driver)
    page.agree_privacy_policy_on_double_confirm()


@given('go to browser mode on landing page')
@when('go to browser mode on landing page')
def go_to_browser_mode_on_landing_page(driver):
    page = pages.LandingPage(driver)
    page.go_to_browser_mode()


# ----- Browser Mode page -------
@then('in browser mode page')
def in_browser_mode_page(driver):
    page = pages.BrowserModePage(driver)
    page.is_in_page()


@when(parse('click [{action}] on browser mode page'))
def click_action_on_browser_mode_page(
        driver,
        action: Literal['search bar', 'login', 'join', 'member benefits', 'brand info', 'agree CTA']
):
    page = pages.BrowserModePage(driver)
    if action == 'search bar':
        page.click_search_bar()
    elif action == 'login':
        page.click_login_button()
    elif action == 'join':
        page.click_signin_button()
    elif action == 'member benefits':
        page.click_member_benefits()
    elif action == 'brand info':
        page.click_brand_info()
    elif action == 'agree CTA':
        page.click_float_message_agree()


@then(parse('visual check brand type [{brand_type}] image in browser mode on landing page'))
def visual_check_brand_image_on_landing_page(driver, visual_check, brand_type):
    page = pages.BrowserModePage(driver)
    actual = page.get_image_from_brand_type(brand_type)
    visual_check(f'browser_mode_brand_type_{brand_type}', actual)


@then('check float message is displayed in browser mode on landing page')
def check_float_message_on_landing_page(driver):
    page = pages.BrowserModePage(driver)
    assert page.is_float_message_displayed()


# ----- Welcome page -------
@then('in welcome page')
def check_in_welcome_page(driver):
    page = pages.LandingWelcomePage(driver)
    assert page.is_in_page()


@when('go to login page on welcome page')
def go_to_login_page_on_welcome_page(driver):
    page = pages.LandingWelcomePage(driver)
    page.go_to_login_page()


# ----- ADS page -------
@then('in ads page')
def check_in_ads_page(driver):
    assert pages.LandingPage(driver).is_ads_displayed(30)


@then('not in ads page')
def check_not_in_ads_page(driver):
    assert pages.LandingPage(driver).is_ads_displayed(5) is False


@when('click skip button in ads page')
def click_skip_button_in_ads_page(driver):
    page = pages.LandingPage(driver)
    page.click_ads_skip_button()


@when('click book now button in ads page')
def click_book_now_button_in_ads_page(driver):
    page = pages.LandingPage(driver)
    page.click_ads_book_now_button()
