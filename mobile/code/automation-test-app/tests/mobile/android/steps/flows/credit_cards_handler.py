import time
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
import allure
from pytest_bdd import given, when
from tests.mobile.android.steps.account_steps import in_account_page


def _go_to_payment_info_page(driver, context:Context):
    pages.NavPage(driver).to_account()
    in_account_page(driver, context)
    pages.AccountPage(driver).go_to_profile_page()
    time.sleep(3)
    pages.AccountProfilePage(driver).go_to_wallet_page()
    time.sleep(3)
    pages.AccountWalletPage(driver).go_to_payment_info_page()
    assert pages.PaymentInfoPage(driver).is_in_page()


@given('remove all credit cards')
@when('remove all credit cards')
def remove_all_credit_cards(driver, context:Context):
    with allure.step('Go to Payment info page'):
        _go_to_payment_info_page(driver, context)
    with allure.step('remove action'):
        for _ in range(20):
            if not pages.PaymentInfoPage(driver).is_have_credit_card():
                break
            pages.PaymentInfoPage(driver).go_to_edit_page(idx=1)
            assert pages.PaymentInfoEditCreditCardPage(driver).is_in_page()
            pages.PaymentInfoEditCreditCardPage(driver).remove_card()
            assert pages.PaymentInfoPage(driver).is_in_page(), 'Remove failed'
    with allure.step('return home page'):
        pages.PaymentInfoPage(driver).back()
        pages.NavPage(driver).to_home()


@given('have a credit card')
def have_a_credit_card(driver, context:Context):
    with allure.step('Go to Payment info page'):
        _go_to_payment_info_page(driver, context)
    with allure.step('Action'):
        if not pages.PaymentInfoPage(driver).is_have_credit_card():
            pages.PaymentInfoPage(driver).go_to_add_page()
            assert pages.PaymentInfoAddCreditCardPage(driver).is_in_page()
            pages.PaymentInfoAddCreditCardPage(driver).input_fields(
                number="370000000000002",
                expire="01/30",
                zip_code='123',
                purpose='个人'
            )
    with allure.step('return home page'):
        pages.PaymentInfoPage(driver).back()
        pages.NavPage(driver).to_home()

