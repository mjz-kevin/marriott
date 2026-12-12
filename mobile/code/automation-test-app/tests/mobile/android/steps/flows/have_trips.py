import allure
from pytest_bdd import given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages

from .make_reservations import make_a_reservation, make_a_point_reservation
from .cancel_reservations import cancel_a_reservation, cancel_all_reservations


@given('have a trip')
@when('have a trip')
def have_a_trip(driver, context:Context):
    """
    Pre-condition: Login User
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床                | 会员房价 灵活退改， |
    """
    pages.NavPage(driver).to_trips()
    if pages.TripsPage(driver).find_reservations_on_current():
        return
    location = '上海'
    property_name = '上海张江海科雅乐轩酒店'
    room_name = '客房, 1 张特大床'
    rate_name = '会员房价 灵活退改，'
    make_a_reservation(driver, context, property_name, room_name, rate_name, location)


@given('have a point trip')
@when('have a point trip')
def have_a_point_trip(driver, context:Context):
    """
    Pre-condition: Point User
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床
    """
    location = '上海'
    property_name = '上海张江海科雅乐轩酒店'
    room_name = '客房, 1 张特大床'
    make_a_point_reservation(driver, context, property_name, room_name, location)
    context.teardown_task.append(cancel_a_reservation)
