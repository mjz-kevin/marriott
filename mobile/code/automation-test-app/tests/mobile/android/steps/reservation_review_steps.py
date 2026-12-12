import time
from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context, Reservation
from tests.mobile.android import pages
import re as _re


@given("in reservation review page")
@then("in reservation review page")
def in_reservation_review_page(driver):
    assert pages.ReservationReviewPage(driver).is_in_page()


@then(parse("property=[{property_name}] on reservation review page"))
@then(parse("rate=[{rate_name}] on reservation review page"))
@then(parse("room=[{room_name}] on reservation review page"))
@then(parse("in property [{property_name}] room [{room_name}] rate [{rate_name}] reservation review page"))
def in_property(driver, property_name=None, room_name=None, rate_name=None):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_in_page()
    assert _page.is_in_page_by_keys(property_name, room_name, rate_name)


@then('check cost total on reservation review page')
@then(parse('check cost total by room count[{room_count}] on reservation review page'))
def check_cost_total_by_room(driver, context: Context, room_count=1):
    _page = pages.ReservationReviewPage(driver)
    _page.check_cost_content()
    _page.check_room_count(room_count)
    context.reservation.cost_mode = 'cash'
    context.reservation.cost_total = _page.get_total_cost()['cash']


@then('check cost total by point on reservation review page')
def check_cost_total_by_point(driver, context: Context):
    _page = pages.ReservationReviewPage(driver)
    _page.check_cost_content(mode='point')
    context.reservation.cost_mode = 'point'
    context.reservation.cost_total_point = _page.get_total_cost('point')['point']


@then('check cost total by cash&point on reservation review page')
def check_cost_total_by_cash_and_point(driver, context: Context):
    _page = pages.ReservationReviewPage(driver)
    _page.check_cost_content(mode='cash+point')
    res = _page.get_total_cost(mode='cash+point')
    context.reservation.cost_mode = 'cash+point'
    context.reservation.cost_total = res['cash']
    context.reservation.cost_total_point = res['point']


@given('have reward on reservation review page')
def have_reservation_on_reservation_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_reward_displayed()


@when('use one FNA on reservation review page')
def use_fna_on_reservation_review_page(driver, context: Context, night_count=1):
    _page = pages.ReservationReviewPage(driver)
    _page.use_fna()
    context.user_data.fna_count = night_count


@then('check use one FNA on reservation review page')
def check_use_fna_reservation_review_page(driver, context: Context):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_use_fna(context.user_data.fna_count)
    assert (_res := _page.get_total_cost('point')['point']) == 0.0, f'Point not display 0.0,actual"{_res}'
    check_cost_total_by_point(driver, context)


@then(parse('check cancellation policy on reservation review page'))
def check_cancellation_policy(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_in_page()


@when("reservation confirm on reservation review page")
def reservation_confirm(driver, context: Context):
    pages.ReservationReviewPage(driver).reservation_confirm()
    time.sleep(5)
    context.teardown_task.append('cancel_a_reservation')


@given("ensure guest and payment on reservation review page")
@when("ensure guest and payment on reservation review page")
def ensure_guest_and_payment(driver):
    review_page = pages.ReservationReviewPage(driver)
    if review_page.is_find_guest_info() and not review_page.is_completed_guest_info_input():
        review_page.go_to_guest_info()
        guest_page = pages.ReservationReviewGuestInfoPage(driver)
        assert guest_page.is_in_page(), "Do not in Guest info page"
        guest_page.input_fields(
            email="James.zhang3@marriott.com",
            first_name="James",
            last_name="Zhang",
            mobile="13311110000",
        )
        assert review_page.is_in_page()
        assert review_page.is_completed_guest_info_input()

    if review_page.is_find_payment_info() and not review_page.is_completed_payment_info_input():
        review_page.go_to_payment_info()
        payment_page = pages.PaymentInfoAddCreditCardPage(driver)
        assert payment_page.is_in_page(), "Do not in Payment info page"
        payment_page.input_fields(
            number="370000000000002",
            expire="01/30",
            holder="James",
            cvv="1234",
        )
        assert review_page.is_in_page()
        assert review_page.is_completed_payment_info_input()


@when("go to guest info on reservation review page")
def go_to_guet_info_on_reservation_confirm_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_find_guest_info(), 'Not find guest info'
    _page.go_to_guest_info()


@when("go to payment info on reservation review page")
def go_to_payment_info_on_reservation_confirm_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_find_payment_info(), 'Not find guest info'
    _page.go_to_payment_info()


@when('go to preference page on reservation review page')
def go_to_preferences_and_accessibility_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_find_preference_and_accessibility(), 'Not find preference and accessibility page'
    _page.go_to_preference_and_accessibility()


@then('check marriott policy for CN on reservation review page')
def check_marriott_policy(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_marriott_policy_for_cn_display()


# --- Guest Info ---
@then("in reservation review guest info page")
def in_reservation_guet_info_page(driver):
    _page = pages.ReservationReviewGuestInfoPage(driver)
    assert _page.is_in_page(), 'Do not in Guest info page'
    assert _page.is_in_page_option_params(), 'Do not in Guest info page'


@then("check option fields text on reservation review guest info page")
def check_option_fields_text_on_reservation_confirm_guet_info_page(driver):
    _page = pages.ReservationReviewGuestInfoPage(driver)
    assert _page._wait_until_displayed(_page.STREET_ADDRESS_INPUT.parent.join(
        '//android.widget.TextView[@text="街道地址（可选）"]'
    ))
    assert _page._wait_until_displayed(_page.CITY_INPUT.parent.join(
        '//android.widget.TextView[@text="城市（可选）"]'
    ))


@when("input required fields on reservation review guest info page")
def input_required_fields_on_reservation_guet_info_page(driver):
    _page = pages.ReservationReviewGuestInfoPage(driver)
    _page.input_fields(
        email='James.zhang3@marriott.com',
        first_name='James',
        last_name='Zhang',
        mobile='13311110000'
    )


@when("clear option fields on reservation review guest info page")
@when(parse("clear fields [{fields}] on reservation review guest info page"))
def clear_fields_on_reservation_guet_info_page(driver, fields=None):
    _page = pages.ReservationReviewGuestInfoPage(driver)
    if not fields:
        _page.clear_input_fields(
            stree_address=True,
            stree_address_2=True,
            city=True,
        )


@then("check guest info completed on reservation review guest info page")
def check_guet_info_completed_on_guet_info_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_completed_guest_info_input()


# --- Payment Info ---
@then("in reservation review payment info page")
def in_reservation_payment_info_page(driver):
    """pre-condition: have credit card"""
    _page = pages.ReservationPaymentInfoPage(driver)
    assert _page.is_in_page(), 'Do not in Payment info page'


@when("modify payment info on reservation review payment info page")
def modify_payment_info_in_reservation_payment_info_page(driver):
    _page = pages.ReservationPaymentInfoPage(driver)
    _page.go_to_edit_page(card_number_last_4='0002')
    edit_page = pages.PaymentInfoEditCreditCardPage(driver)
    edit_page.input_fields(
        number='370000000000002',
        expire='0130',
    )
    _page.done()


@when("input required fields on reservation review payment info page")
def input_required_fields_on_reservation_payment_info_page(driver):
    _page = pages.PaymentInfoAddCreditCardPage(driver)
    _page.input_fields(
        number='370000000000002',
        expire='01/30',
        holder='James',
        cvv='1234',
    )


@then("check payment info completed on reservation review payment info page")
def check_guet_info_completed_on_guet_info_page(driver):
    _page = pages.ReservationReviewPage(driver)
    assert _page.is_completed_payment_info_input()


# --- Preference & Accessibility ---
@then("in reservation review preference page")
def in_reservation_preference_page(driver):
    _page = pages.ReservationReviewPreferencePage(driver)
    assert _page.is_in_page(), 'Do not in Preference & Accessibility page'


@when("request feather free room on reservation review preference page")
def select_fields_on_reservation_preference_page(driver, context: Context):
    _page = pages.ReservationReviewPreferencePage(driver)
    _page.select_feather_free_room()
    context.reservation.preference.append('已申请无羽绒客房')
