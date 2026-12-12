from pytest_bdd import given, then, when
from pytest_bdd.parsers import parse

from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("in login page")
def assert_in_login_page(driver):
    _page = pages.LoginPage(driver)
    assert _page.is_in_page()


@when("go to join marriott page on login page")
def go_to_signin_page(driver):
    _page = pages.LoginPage(driver)
    _page.go_to_signin_page()


@when("go to need-to-help page on login page")
def go_to_need_to_help_page(driver):
    _page = pages.LoginPage(driver)
    _page.go_to_need_to_help()


@when("go to activate-account page on login page")
def go_to_activate_account_page(driver):
    _page = pages.LoginPage(driver)
    _page.go_to_activate_account_page()


# ======== Need Help =============
@then("in login-need-to-help page")
def check_in_login_need_to_help(driver):
    _page = pages.LoginNeedToHelpPage(driver)
    assert _page.is_in_page()


@when("go to forget-password page on login-need-to-help page")
def go_to_forget_password_page(driver):
    _page = pages.LoginNeedToHelpPage(driver)
    _page.go_to_forget_password()


# ========= Activate Account ===========
@then("in activate-account page")
def check_in_activate_account_page(driver):
    _page = pages.LoginActivateAccountPage(driver)
    assert _page.is_in_page()


@when('click member icon on activate-account page')
def click_member_icon(driver):
    _page = pages.LoginActivateAccountPage(driver)
    _page.click_member_icon()


@then('check forget member number sheet displayed on activate-account page')
def check_forget_member_number_sheet(driver):
    _page = pages.LoginActivateAccountPage(driver)
    assert _page.is_forget_member_number_sheet_displayed()


# ========= Forget Password ===========
@then("in forget-password page")
def check_in_forget_password_page(driver):
    _page = pages.LoginForgetPasswordPage(driver)
    assert _page.is_in_page()


@when(parse(
    "input account[{account}] firstname[{firstname}] lastname[{lastname}] country[{country}] on forget-password page"))
def input_account_firstname_lastname_on_forget_password_page(driver, account, firstname, lastname, country):
    _page = pages.LoginForgetPasswordPage(driver)
    _page.input_fields(
        account=account,
        first_name=firstname,
        last_name=lastname,
        country=country
    )


# ========= Reset Password ===========
@then("in reset-password page")
def check_in_reset_password_page(driver):
    _page = pages.LoginResetPasswordPage(driver)
    assert _page.is_in_page()


@when('click resend by email on reset-password page')
def click_resend_by_email_on_reset_password_page(driver):
    _page = pages.LoginResetPasswordPage(driver)
    _page.click_send_reset_password_link_by_email()


@then("check resnd by email displayed on reset-password page")
def check_in_resend_by_email_on_reset_password_page(driver):
    _page = pages.LoginResetPasswordPage(driver)
    assert _page.is_resend_password_link_by_email_sheet_display()
