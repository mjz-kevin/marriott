import datetime
import time
from typing import Optional, Literal, List
from pytest_bdd import given, when, then
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@when("go to home page")
@given("go to home page")
def go_to_home_page(driver):
    pages.NavPage(driver).to_home()


@given("in home page")
def in_home_page(driver):
    home = pages.HomePage(driver)
    if home.is_in_page() is False:
        pages.NavPage(driver).to_home()
        assert home.is_in_page()


@then("in home page")
def assert_in_home_page(driver):
    home = pages.HomePage(driver)
    assert home.is_in_page()


@then("not in home page")
def assert_not_in_home_page(driver):
    home = pages.HomePage(driver)
    assert home.is_in_page(times=9) is False


@when(parse("find hotel by location={location}"))
@when(parse("find hotel by destination={destination}"))
@when("click find hotel")
def find_hotel(driver, location=None, destination=None):
    home = pages.HomePage(driver)
    if location:
        switch_location_on_home_page(driver=driver, location=location)
    if destination:
        switch_destination_on_home_page(driver=driver, destination=destination)
    home.click_find_hotel_button()
    time.sleep(5)  # wait for page to load


@when(parse("switch destination[{destination}] on home page"))
def switch_destination_on_home_page(driver, destination):
    home = pages.HomePage(driver)
    home.go_to_location_view()
    location_page = pages.LocationPage(driver)
    assert location_page.is_in_page()
    location_page.input_destination(destination)
    location_page.select_destination_by_index(0)


@when(parse("switch location[{location}] on home page"))
def switch_location_on_home_page(driver, location):
    home = pages.HomePage(driver)
    home.go_to_location_view()
    location_page = pages.LocationPage(driver)
    assert location_page.is_in_page()
    location_page.switch_location_in_poplar_destinations(location)


@when('go to location page on home page')
def go_to_location_on_home_page(driver):
    home = pages.HomePage(driver)
    home.go_to_location_view()


@when("select flexible date on home page")
def select_flexible_date_on_home_page(driver):
    pages.HomePage(driver).go_to_date_view()
    _page = pages.CalendarPage(driver)
    assert _page.is_in_page()
    _page.switch_flexible(select=True)


@when(parse("select date [{start}] on home page"))
@when(parse("select date [{start}to{end}] on home page"))
def select_date_on_home_page(driver, context: Context, start=None, end=None):
    """
    :param driver:
    :param context:
    :param start: 2026-10-1
    :param end: 2026-10-1
    :return:
    """
    if start:
        start = datetime.datetime.strptime(start, '%Y-%m-%d').date()
        context.search.start_date = start
    if end:
        end = datetime.datetime.strptime(end, '%Y-%m-%d').date()
        context.search.end_date = end
    pages.HomePage(driver).go_to_date_view()
    _page = pages.CalendarPage(driver)
    assert _page.is_in_page()
    _page.select_date(start=start, end=end)


@when(parse("switch room[{room}] on home page"))
@when(parse("switch guest[{guest}] on home page"))
@when(parse("switch kid[{kid}] ages[{kid_age}] on home page"))
@when(parse("switch pet[{pet}] on home page"))
def switch_room_and_guest_on_home_page(
        driver,
        room: Optional[str] = None,
        guest: Optional[str] = None,
        kid: Optional[str] = None,
        kid_age: Optional[str] = None,
        pet: Literal['yes', 'no', None] = None
):
    home = pages.HomePage(driver)
    r_a_g = pages.RoomAndGuestPage(driver)
    if room:
        home.go_to_room_and_guest_view()
        r_a_g.select_room(int(room))
    if guest:
        home.go_to_room_and_guest_view()
        r_a_g.select_guest(int(guest))
    if kid:
        assert kid_age, 'need kig age parameter'
        ages = [a.strip() for a in kid_age.split(",") if a.strip()]
        assert int(kid) == len(ages), 'kid count needs to be equal to len(ages)'
        home.go_to_room_and_guest_view()
        r_a_g.select_kid(int(kid), ages)
    if pet:
        home.go_to_room_and_guest_view()
        with_pet = True if pet == 'yes' else False
        r_a_g.switch_with_pet(with_pet)


@when('go to specific rate view')
def go_to_specific_rate_view(driver):
    home = pages.HomePage(driver)
    home.go_to_special_rate_view()


@when(parse("add special code [{code}] on home page"))
@when(parse("add special codes [{codes}] on home page"))
def add_special_code_on_home_page(driver, code=None, codes=None):
    _page = pages.SpecialCodePage(driver)
    if not _page.is_in_page():
        go_to_specific_rate_view(driver)
    if code:
        _page.add(code)
    if codes:
        codes = [i.strip() for i in codes.split(',')]
        _page.add(*codes)


@given("use point on home page")
@when("use point on home page")
def use_point_on_home_page(driver):
    home = pages.HomePage(driver)
    home.click_use_point_text()


@given("click find hotel button on home page")
def user_click_find_hotel_button(driver, user_type):
    home = pages.HomePage(driver)
    home.click_find_hotel_button()
    time.sleep(5)  # wait for page to load


@when("go to join marriott view on home page")
def go_to_join_marriott_view_on_home_page(driver):
    home = pages.HomePage(driver)
    home.go_to_join_marriott_view()


@then('check member banner content on home page')
def check_member_banner_content_on_home_page(driver, context: Context):
    home = pages.HomePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    home.check_member_info_banner(member_type)


@then('check explore more banner displayed on home page')
def check_explore_more_banner_display_on_home_page(driver, context: Context):
    home = pages.HomePage(driver)
    assert home.is_explore_more_banner_displayed()


@when('click explore more banner card 1')
def click_explore_more_banner_card_1(driver):
    home = pages.HomePage(driver)
    home.click_explore_more_banner_card_1()


@when('click explore more banner card 2')
def click_explore_more_banner_card_2(driver):
    home = pages.HomePage(driver)
    home.click_explore_more_banner_card_2()


@when('click explore more banner card 3')
def click_explore_more_banner_card_3(driver):
    home = pages.HomePage(driver)
    home.click_explore_more_banner_card_3()


# ------- Notification Prompt ------------
@then('check notification nudge on home page')
def check_notification_nudge_on_home_page(driver):
    home = pages.HomePage(driver)
    assert home.is_notification_nudge_prompt_appear()


@then('check notification fullscreen on home page')
def check_notification_fullscreen_on_home_page(driver, context: Context):
    home = pages.HomePage(driver)
    assert home.is_notification_fullscreen_prompt_displayed()


# -------- Visual Check ----------
@then('visual check home hero on home page')
def visual_check_home_hero_on_home_page(driver, context: Context, visual_check):
    home = pages.HomePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    time.sleep(10)
    actual = home.get_home_hero_image()
    visual_check(f'home_page_home_hero_{member_type.value}', actual)


@then('visual check member banner on home page')
def visual_check_member_banner_on_home_page(driver, context: Context, visual_check):
    home = pages.HomePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = home.get_member_banner_image()
    visual_check(f'home_page_member_banner_{member_type.value}', actual)
