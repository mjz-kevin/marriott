import time
from typing import Dict

from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@given("in reservation confirm page")
@then("in reservation confirm page")
def in_reservation_confirm_page(driver, context: Context):
    _page = pages.ReservationConfirmPage(driver)
    assert _page.is_in_page()
    context.reservation.confirm_number = _page.get_confirmation_number()


@given(parse("in property [{property_name}] room [{room_name}] reservation confirm page"))
@then(parse("in property [{property_name}] room [{room_name}] reservation confirm page"))
def in_property_confirm_page(driver, context: Context, property_name, room_name):
    _page = pages.ReservationConfirmPage(driver)
    assert _page.is_in_page()
    assert _page.is_in_page_by_keys(property_name, room_name)
    context.reservation.confirm_number = _page.get_confirmation_number()


@when("done on reservation confirm page")
def done_on_reservation_confirm_page(driver):
    _page = pages.ReservationConfirmPage(driver)
    _page.done()
    _page.skip_check_in()


@then("check cost total on reservation confirm page")
def check_cost_total_on_reservation_confirm_page(driver, context: Context):
    _page = pages.ReservationConfirmPage(driver)
    _mode = context.reservation.cost_mode
    assert _mode
    res = _page.get_total_cost(_mode)
    if _mode == 'cash':
        _cost = context.reservation.cost_total
        assert _cost is not None, 'context has no cost_total'
        assert res[_mode] == _cost, f'cost_total is equal to {_cost}'

    elif _mode == 'point':
        _cost = context.reservation.cost_total_point
        assert _cost is not None, 'context has no cost_total_point'
        assert res[_mode] == _cost, f'cost_total_point is equal to {_cost}'
    else:
        assert (_cash := context.reservation.cost_total) is not None, 'context has no cost_total'
        assert (_point := context.reservation.cost_total_point) is not None, 'context has no cost_total_point'
        assert res['cash'] == _cash, f'cost_total is equal to {_cash}'
        assert res['point'] == _point, f'cost_total_point is equal to {_point}'


@then("check preference on reservation confirm page")
def check_preference_on_reservation_confirm_page(driver, context: Context):
    _page = pages.ReservationConfirmPage(driver)
    assert context.reservation.preference is not None, 'context has no preference'
    _page.check_preference(*context.reservation.preference)
