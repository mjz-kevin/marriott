import allure
from pytest_bdd import given, when
from pytest_bdd.parsers import parse

from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
from tests.mobile.android.steps.home_steps import (
    find_hotel,
    in_home_page,
    use_point_on_home_page,
    switch_room_and_guest_on_home_page,
)
from tests.mobile.android.steps.property_detail_steps import (
    go_to_rate_list_page_on_property_detail_page,
    in_property_detail_page_by_name as assert_property_detail,
    in_property_detail_page,
)
from tests.mobile.android.steps.property_list_steps import (
    click_property_name_in_property_list,
    find_hotel_element_in_property_list,
    the_property_list_page_is_displayed,
)
from tests.mobile.android.steps.rate_list_steps import (
    in_property_detail_page_by_name as assert_rate_list,
    select_rate,
    in_rate_list_page,
)
from tests.mobile.android.steps.reservation_review_steps import (
    in_property as assert_reservation_confirm,
    reservation_confirm,
    ensure_guest_and_payment, in_reservation_review_page
)
from tests.mobile.android.steps.reservation_confirm_steps import (
    in_property_confirm_page,
    done_on_reservation_confirm_page, in_reservation_confirm_page,
)
from tests.mobile.android.steps.trips_steps import current_reservation_in_trips_page


@given(parse("make a reservation at [{property_name}] room [{room_name}] rate [{rate_name}] in [{location}]"))
@when(parse("make a reservation at [{property_name}] room [{room_name}] rate [{rate_name}] in [{location}]"))
def make_a_reservation(driver, context: Context, property_name, room_name, rate_name, location):
    """Home → Search → Hotel → Rate → Confirm → Review → Trips，确认号写入 context.reservation.confirm_number。"""
    with allure.step("Search hotel from home"):
        in_home_page(driver)
        find_hotel(driver=driver, location=location)
        the_property_list_page_is_displayed(driver)

    with allure.step(f"Open property {property_name}"):
        find_hotel_element_in_property_list(driver, property_name)
        click_property_name_in_property_list(driver, property_name)
        assert_property_detail(driver, context, property_name=property_name)

    with allure.step(f"Select room {room_name} / rate {rate_name}"):
        go_to_rate_list_page_on_property_detail_page(driver)
        assert_rate_list(driver, property_name)
        select_rate(driver, context, room_name, rate_name)
        assert_reservation_confirm(driver, property_name, room_name, rate_name)

    with allure.step("Fill guest/payment if needed and confirm"):
        ensure_guest_and_payment(driver)
        reservation_confirm(driver, context)

    with allure.step("Finish review and land on trips"):
        in_property_confirm_page(driver, context, property_name, room_name)
        done_on_reservation_confirm_page(driver)
        current_reservation_in_trips_page(driver, context)

    with allure.step("Return home page"):
        pages.NavPage(driver).to_home()

    context.reservation.property_name = property_name
    context.reservation.room_name = room_name
    context.reservation.rate_name = rate_name
    context.search.location = location


@given(parse("make a reservation that has [{room_count}] rooms"))
@when(parse("make a reservation that has [{room_count}] rooms"))
def make_a_reservation_that_has_rooms(driver, context: Context, room_count):
    """Home → Search → Hotel → Rate → Confirm → Review → Trips，确认号写入 context.reservation.confirm_number。"""
    location = '上海'
    with allure.step("Search hotel from home"):
        in_home_page(driver)
        switch_room_and_guest_on_home_page(driver, room=room_count)
        find_hotel(driver=driver, location=location)
        the_property_list_page_is_displayed(driver)

    with allure.step(f"Open property"):
        click_property_name_in_property_list(driver)
        in_property_detail_page(driver, context)

    with allure.step(f"Select room / rate"):
        go_to_rate_list_page_on_property_detail_page(driver)
        in_rate_list_page(driver)
        select_rate(driver, context)

    with allure.step("Fill guest/payment if needed and confirm"):
        in_reservation_review_page(driver)
        ensure_guest_and_payment(driver)
        reservation_confirm(driver, context)

    with allure.step("Finish review and land on trips"):
        in_reservation_confirm_page(driver, context)
        done_on_reservation_confirm_page(driver)
        current_reservation_in_trips_page(driver, context)

    with allure.step("Return home page"):
        pages.NavPage(driver).to_home()

    context.search.location = location


@given(parse("make a point reservation at [{property_name}] room [{room_name}] rate [{rate_name}] in [{location}]"))
@when(parse("make a point reservation at [{property_name}] room [{room_name}] rate [{rate_name}] in [{location}]"))
def make_a_point_reservation(driver, context: Context, property_name, room_name, location):
    """Home → Search → Hotel → Rate → Confirm → Review → Trips，确认号写入 context.reservation.confirm_number。"""
    with allure.step("Search hotel from home"):
        in_home_page(driver)
        use_point_on_home_page(driver)
        find_hotel(driver=driver, location=location)
        the_property_list_page_is_displayed(driver)

    with allure.step(f"Open property {property_name}"):
        find_hotel_element_in_property_list(driver, property_name)
        click_property_name_in_property_list(driver, property_name)
        assert_property_detail(driver, context, property_name=property_name)

    rate_name = '兑换'
    with allure.step(f"Select room {room_name} / rate {rate_name}"):
        go_to_rate_list_page_on_property_detail_page(driver)
        assert_rate_list(driver, property_name)
        select_rate(driver, context, room_name, rate_name)
        assert_reservation_confirm(driver, property_name, room_name, rate_name)

    with allure.step("Fill guest/payment if needed and confirm"):
        ensure_guest_and_payment(driver)
        reservation_confirm(driver, context)

    with allure.step("Finish review and land on trips"):
        in_property_confirm_page(driver, context, property_name, room_name)
        done_on_reservation_confirm_page(driver)
        current_reservation_in_trips_page(driver, context)

    with allure.step("Return home page"):
        pages.NavPage(driver).to_home()

    context.reservation.property_name = property_name
    context.reservation.room_name = room_name
    context.reservation.rate_name = rate_name
    context.search.location = location
