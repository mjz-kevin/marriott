import allure
from pytest_bdd import given, when

from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
from tests.mobile.android.steps.reservation_view_steps import (
    cancel_on_reservation_view_page,
    in_reservation_view_page,
)
from tests.mobile.android.steps.trips_steps import (
    go_to_trips_page,
    select_current_reservation_in_trips_page,
)

_MAX_CANCEL_ROUNDS = 10


def _open_reservation_to_cancel(driver, context:Context):
    go_to_trips_page(driver)
    if context.reservation.confirm_number:
        trips = pages.TripsPage(driver)
        assert trips.is_find_reservation_on_current(context.reservation.confirm_number), (
            f'Not found the reservation {context.reservation.confirm_number}'
        )
        select_current_reservation_in_trips_page(driver, context)
    else:
        context.reservation.confirm_number = pages.TripsPage(driver).select_available_reservation_on_current()
    in_reservation_view_page(driver)


@given("cancel reservation")
@when("cancel reservation")
def cancel_a_reservation(driver, context:Context):
    """Trips → 选择订单 → 预订详情 → 取消 → 已取消 tab。确认号使用/写入 context.reservation.confirm_number。"""
    with allure.step("Open reservation from trips"):
        _open_reservation_to_cancel(driver, context)

    with allure.step("Cancel reservation on view/detail"):
        cancel_on_reservation_view_page(driver, context)

    with allure.step("Verify canceled reservation in trips"):
        trips = pages.TripsPage(driver)
        assert trips.is_in_page()
        assert trips.is_find_reservation_on_cancel(context.reservation.confirm_number), (
            f'Not found the canceled reservation {context.reservation.confirm_number}'
        )


@given("cancel all reservations")
@when("cancel all reservations")
def cancel_all_reservations(driver, context:Context):
    """取消当前旅程 Tab 下所有可取消订单；没有订单时直接返回。"""
    with allure.step("Cancel all current reservations"):
        go_to_trips_page(driver)
        trips = pages.TripsPage(driver)
        for _ in range(_MAX_CANCEL_ROUNDS):
            numbers = trips.get_confirm_numbers_on_current(timeout=5)
            if not numbers:
                return
            context.reservation.confirm_number = numbers[0]
            cancel_a_reservation(driver, context)
        remaining = trips.get_confirm_numbers_on_current(timeout=5)
        assert not remaining, f"Still have reservations after cancel all: {remaining}"
