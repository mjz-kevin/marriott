import time
from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@given("in reservation view page")
@then("in reservation view page")
def in_reservation_view_page(driver):
    assert pages.ReservationViewPage(driver).is_in_page()


@given(parse("in property [{property_name}] reservation view page"))
@then(parse("in property [{property_name}] reservation view page"))
def in_property_view_page(driver, context: Context, property_name):
    _page = pages.ReservationViewPage(driver)
    assert _page.is_in_page()
    assert _page.is_in_page_by_keys(property_name)


@when("cancel reservation on reservation view page")
def cancel_on_reservation_view_page(driver, context: Context):
    pages.ReservationViewPage(driver).to_detail()
    detail_page = pages.ReservationViewDetailPage(driver)
    assert detail_page.is_in_page()
    assert detail_page.is_in_page_by_keys(context.reservation.confirm_number)
    detail_page.cancel_reservation()


@when("cancel some room on reservation view page")
def cancel_some_room_on_reservation_view_page(driver, context: Context):
    pages.ReservationViewPage(driver).to_detail()
    detail_page = pages.ReservationViewDetailPage(driver)
    assert detail_page.is_in_page()
    assert detail_page.is_in_page_by_keys(context.reservation.confirm_number)
    user_id = context.user_info.user_id
    user_pwd = context.user_info.user_pwd
    detail_page.cancel_some_room(user_id, user_pwd)


@when("click call icon on reservation view page")
def click_call_icon_on_reservation_view_page(driver, context: Context):
    pages.ReservationViewPage(driver).click_call()


@when("click direction icon on reservation view page")
def click_direction_icon_on_reservation_view_page(driver, context: Context):
    pages.ReservationViewPage(driver).click_direction()


@when("go to detail on reservation view page")
def go_to_detail_on_reservation_view_page(driver, context: Context):
    pages.ReservationViewPage(driver).to_detail()


@then("no modify action on reservation view page")
def no_modify_action_on_reservation_view_page(driver, context: Context):
    _page = pages.ReservationViewPage(driver)
    assert _page.check_quick_action(_page.MODIFY_BUTTON) is False


@then("no modify action on reservation view detail page")
def no_modify_action_on_reservation_view_detail_page(driver, context: Context):
    _page = pages.ReservationViewDetailPage(driver)
    assert not _page.is_modify_pop_up_display(), 'modify pop up display'
    assert not _page.is_modify_text_display(), 'modify text display'
