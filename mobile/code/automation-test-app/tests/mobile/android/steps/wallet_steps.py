import time
from pytest_bdd import then, parsers, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then('in wallet page')
def in_wallet_page(driver):
    assert pages.AccountWalletPage(driver).is_in_page()


@given("in wallet page")
@when("go to wallet page")
def go_to_wallet_page(driver):
    pages.NavPage(driver).to_account()
    time.sleep(1)
    pages.AccountPage(driver).go_to_wallet_page()
    time.sleep(1)
    in_wallet_page(driver)


@when('go to reward page on wallet page')
def go_to_reward_page_on_wallet_page(driver):
    pages.AccountWalletPage(driver).go_to_reward_page()


@when('go to payment page on wallet page')
def go_to_payment_page_on_wallet_page(driver):
    pages.AccountWalletPage(driver).go_to_payment_info_page()


@then('check the NUA is displayed')
def check_nua_is_displayed(driver):
    assert pages.AccountRewardPage(driver).is_in_page()
    assert pages.AccountRewardPage(driver).is_nua_display()
