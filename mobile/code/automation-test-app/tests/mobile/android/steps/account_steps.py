from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context, WishData
from tests.mobile.android import pages
from tests.mobile.common.user_type import UserType


@when("go to account page")
@given("in account page")
def in_account_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    if context.user_info.user_type == UserType.guest:
        pages.NavPage(driver).to_account()
    else:
        if not _page.is_in_page_by_member(timeout=5):
            pages.NavPage(driver).to_account()
            assert _page.is_in_page_by_member()


@then("in account page")
def assert_in_account_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    if context.user_info.user_type == UserType.guest:
        pass
    else:
        assert _page.is_in_page_by_member()


@when('go to profile page on account page')
def go_to_profile_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    _page.go_to_profile_page()


@when('go to benefit page on account page')
def go_to_benefit_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    _page.go_to_exclusive_benefit_page()


@when('find wish list on account page')
def find_wish_list_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    _page.find_wish_list()


@when('go to wish list page on account page')
def go_to_wish_list_page(driver, context: Context):
    _page = pages.AccountPage(driver)
    _page.go_to_wish_list_page()


@then('check currently saved property in wish list on account page')
@then(parse('check save property [{property_name}] in wish list on account page'))
def check_save_property_page(driver, context: Context, property_name=None):
    if property_name:
        pages.AccountPage(driver).check_property_in_wish_list(property_name=property_name)
    else:
        for item in context.user_data.wish_list:
            pages.AccountPage(driver).check_property_in_wish_list(
                property_name=item.property_name,
                folder_name=item.folder_name,
            )


# -------Wish List --------
@then("in wish list page")
def assert_in_wish_list_page(driver, context: Context):
    _page = pages.AccountWishListPage(driver)
    assert _page.is_in_page()


@then('check currently wish in wish list page')
@then(parse('check wish [{wish_name}] in wish list page'))
def check_wish_in_wish_list_page(driver, context: Context, wish_name=None):
    _page = pages.AccountWishListPage(driver)
    if wish_name is None:
        wish_name = context.user_data.wish_list[0].folder_name
    assert _page.find_folder(wish_name)


@when('create wish on wish list page')
def create_wish_on_wish_list_page(driver, context: Context):
    _page = pages.AccountWishListPage(driver)
    _page.click_add_button()
    assert _page.is_create_bottom_sheet_displayed()
    folder_name = _page.create()
    context.user_data.wish_list.append(WishData(folder_name=folder_name))
    context.teardown_task.append('remove_current_wish_list')


# ------- Benefit Page ---------
@then('in account-benefit page')
def in_benefit_page(driver, context: Context):
    _page = pages.AccountBenefitPage(driver)
    assert _page.is_in_page()


@then('visual check header image on account-benefit page')
def visual_check_header_image(driver, context: Context, visual_check):
    _page = pages.AccountBenefitPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_header_image()
    visual_check(f'account_benefit_header_by_user_{member_type.value}', actual)


@then('visual check items image on account-benefit page')
def visual_check_items_image(driver, context: Context, visual_check):
    _page = pages.AccountBenefitPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_items_image(member_type)
    baseline = _page.get_items_image_baseline(member_type)
    visual_check(baseline, actual)
