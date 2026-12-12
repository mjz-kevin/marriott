import time
from pytest_bdd import then, parsers, given, when
from pytest_bdd.parsers import parse
from .base_steps import BaseSteps
from tests.mobile.android.utils.generate_context import Context, Reservation, WishData
from tests.mobile.android import pages


@given("in property detail page")
@then("in property detail page")
def in_property_detail_page(driver, context: Context):
    _page = pages.PropertyDetailPage(driver)
    assert _page.is_in_page()
    context.reservation.property_name = _page.get_property_name()


@given(parse("in property [{property_name}] detail page"))
@then(parse("in property [{property_name}] detail page"))
def in_property_detail_page_by_name(driver, context: Context, property_name, ):
    _page = pages.PropertyDetailPage(driver)
    assert _page.is_in_page()
    assert _page.is_in_page_by_name(property_name)
    context.reservation.property_name = property_name


@when("go to rate list page on property detail page")
def go_to_rate_list_page_on_property_detail_page(driver):
    pages.PropertyDetailPage(driver).go_to_rate_list_page()


@then("flexible date is display on property detail page")
def flexible_date_page_display_correctly_on_property_detail_page(driver):
    assert pages.CalendarPage(driver).is_in_page()
    assert pages.CalendarPage(driver).is_display_price()


@when('select checkin&checkout date in flexible date on property detail page')
def select_checkin_date_page_on_property_detail_page(driver, context: Context):
    _page = pages.CalendarPage(driver)
    _page.select_date()


@given(parse("explore item [{explore_item}] is displayed on property detail page"))
@when(parse("find explore item [{explore_item}] on property detail page"))
def find_explore_item_on_property_detail_page(driver, explore_item):
    assert pages.PropertyDetailPage(driver).is_find_explore_item(explore_item)


@when(parse("click explore item [{explore_item}] on property detail page"))
def click_explore_item_on_property_detail_page(driver, explore_item):
    pages.PropertyDetailPage(driver).click_explore_item(explore_item)


@then(parse("check explore item [{explore_item}] page display correctly on property detail page"))
def check_explore_item_page_display_correctly_on_property_detail_page(driver, explore_item):
    assert pages.PropertyDetailPage(driver).is_in_explore_item_page(explore_item)


@then(parse("check explore item feature [{feature_name}] display correctly on property detail page"))
def check_explore_item_feature_page_display_correctly_on_property_detail_page(driver, feature_name):
    pages.PropertyDetailPage(driver).check_explore_item_feature_detail_display(feature_name)


@when('click favorite button on property detail page')
def click_favorite_button(driver):
    _page = pages.PropertyDetailPage(driver)
    assert _page._click(_page.FAVORITE_BUTTON)


@then('wishlist is displayed on property detail page')
def wishlist_page_display_correctly_on_property_detail_page(driver):
    _page = pages.PropertyDetailPage(driver)
    assert _page.is_wish_list_display(), 'wishlist is not displayed on property detail page'


@then('wishlist is displayed by guest on property detail page')
def wishlist_page_display_correctly_by_guest_on_property_detail_page(driver):
    _page = pages.PropertyDetailPage(driver)
    assert _page.is_wish_list_display_by_guest(), 'wishlist is not displayed on property detail page'


@when('save wishlist on property detail page')
def save_wishlist_on_property_detail_page(driver, context: Context):
    _page = pages.PropertyDetailPage(driver)
    folder_name = _page.save_wish_list()
    context.user_data.wish_list.append(WishData(
        folder_name=folder_name,
        property_name=context.reservation.property_name,
    ))
    context.teardown_task.append('remove_current_wish_list')


@then(parse("visual check explore item feature [{feature_name}] on property detail page"))
def visual_check_explore_item_feature_page_display_correctly_on_property_detail_page(driver, visual_check,
                                                                                     feature_name):
    _page = pages.PropertyDetailPage(driver)
    actual = _page.get_explore_item_feature_detail_image(feature_name)
    visual_check(f'explore_item_feature_{feature_name}', actual)
