from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context, WishData
from tests.mobile.android import pages
from tests.mobile.common.user_type import UserType


@then("in ambassador-preference page")
def assert_in_ambassador_preference_page(driver, context: Context):
    _page = pages.AmbassadorPreferencePage(driver)
    assert _page.is_in_page()


@when('go to personal-info page on ambassador-preference page')
def go_to_personal_info_page_on_ambassador_preference_page(driver):
    _page = pages.AmbassadorPreferencePage(driver)
    _page.go_to_personal_info_page()


@when('go to ambassador-service page on ambassador-preference page')
def go_to_service_page_on_ambassador_preference_page(driver):
    _page = pages.AmbassadorPreferencePage(driver)
    _page.go_to_ambassador_service_page()


@when('go to ambassador-experiences page on ambassador-preference page')
def go_to_experiences_page_on_ambassador_preference_page(driver):
    _page = pages.AmbassadorPreferencePage(driver)
    _page.go_to_experiences_page()


@then('visual check on ambassador-preference page')
def assert_visual_check_on_ambassador_preference_page(driver, context, visual_check):
    _page = pages.AmbassadorPreferencePage(driver)
    actual = _page.get_screen_image()
    visual_check(f'ambassador_preference', actual)


# --------- Personal Info -----------
@then("in ambassador-personal-info page")
def assert_in_ambassador_personal_info_page(driver, context):
    _page = pages.AmbassadorPersonalInfoPage(driver)
    assert _page.is_in_page()


@when('go to pets page on ambassador-personal-info page')
def go_to_pets_page_on_ambassador_personal_info_page(driver):
    _page = pages.AmbassadorPersonalInfoPage(driver)
    _page.go_to_pets_page()


@when('go to children page on ambassador-personal-info page')
def go_to_children_page_on_ambassador_personal_info_page(driver):
    _page = pages.AmbassadorPersonalInfoPage(driver)
    _page.go_to_children_page()


@then('visual check on ambassador-personal-info page')
def assert_visual_check_on_ambassador_personal_info_page(driver, context, visual_check):
    _page = pages.AmbassadorPersonalInfoPage(driver)
    actual = _page.get_screen_image()
    visual_check(f'ambassador_personal_info', actual)


@then('in ambassador-children page')
def assert_in_ambassador_children_page(driver, context):
    _page = pages.AmbassadorChildrenPage(driver)
    assert _page.is_in_page()


@then('visual check on ambassador-children page')
def assert_visual_check_on_ambassador_children_page(driver, context, visual_check):
    _page = pages.AmbassadorChildrenPage(driver)
    actual_top = _page.get_image_at_the_top()
    visual_check(f'ambassador_children_at_top', actual_top)
    actual_bottom = _page.get_image_at_the_bottom()
    visual_check(f'ambassador_children_at_bottom', actual_bottom)


@then('in ambassador-pets page')
def assert_in_ambassador_pets_page(driver, context):
    _page = pages.AmbassadorPetsPage(driver)
    assert _page.is_in_page()


@then('visual check on ambassador-pets page')
def assert_visual_check_on_ambassador_pets_page(driver, context, visual_check):
    _page = pages.AmbassadorPetsPage(driver)
    actual_top = _page.get_image_at_the_top()
    visual_check(f'ambassador_pets_at_top', actual_top)
    actual_bottom = _page.get_image_at_the_bottom()
    visual_check(f'ambassador_pets_at_bottom', actual_bottom)


# --------- Ambassador Service -----------
@then('in ambassador-service page')
def assert_in_ambassador_service_page(driver, context):
    _page = pages.AmbassadorServicePage(driver)
    assert _page.is_in_page()


@then('visual check on ambassador-service page')
def assert_visual_check_on_ambassador_service_page(driver, context, visual_check):
    _page = pages.AmbassadorServicePage(driver)
    actual_top = _page.get_image_at_the_top()
    visual_check(f'ambassador_service_top', actual_top)
    actual_bottom = _page.get_image_at_the_bottom()
    visual_check(f'ambassador_service_bottom', actual_bottom)


# --------- Ambassador Experiences -----------
@then('in ambassador-experiences page')
def assert_in_ambassador_service_page(driver, context):
    _page = pages.AmbassadorExperiencesPage(driver)
    assert _page.is_in_page()


@then('visual check on ambassador-experiences page')
def assert_visual_check_on_ambassador_experiences_page(driver, context, visual_check):
    _page = pages.AmbassadorExperiencesPage(driver)
    actual = _page.get_content_image()
    visual_check(f'ambassador_experiences', actual)
