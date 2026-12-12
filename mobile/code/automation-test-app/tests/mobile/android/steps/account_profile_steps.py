from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages


@then("in account-profile page")
@given("in account-profile page")
def assert_in_account_profile_page(driver):
    _page = pages.AccountProfilePage(driver)
    assert _page.is_in_page()


@when('go to preference page on account-profile page')
def go_to_preference_page(driver):
    _page = pages.AccountProfilePage(driver)
    _page.go_to_preference_page()


@when('go to lifetime-progress page on account-profile page')
def go_to_lifetime_progress_page(driver):
    _page = pages.AccountProfilePage(driver)
    _page.go_to_lifetime_progress_page()


@when('go to wallet page on account-profile page')
def go_to_wallet_page(driver):
    _page = pages.AccountProfilePage(driver)
    _page.go_to_wallet_page()


@when('go to collected-personal-info page on account-profile page')
def go_to_collected_personal_info_page(driver):
    _page = pages.AccountProfilePage(driver)
    _page.go_to_collected_personal_info_page()


@then('visual check content view on account-profile page')
def visual_check_content_view_page_on_account_page(driver, context: Context, visual_check):
    _page = pages.AccountProfilePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual_top = _page.get_image_at_the_top()
    visual_check(f'account_profile_at_the_top_by_user_{member_type.value}', actual_top)
    actual_bottom = _page.get_image_at_the_bottom()
    visual_check(f'account_profile_at_the_bottom_by_user_{member_type.value}', actual_bottom)


# --------- Lifetime Progress ------------
@then('in lifetime-progress page')
def assert_in_lifetime_progress_page(driver):
    _page = pages.AccountLifetimeProgressPage(driver)
    assert _page.is_in_page()


@when('go to lifetime-share page on lifetime-profile page')
def go_to_lifetime_share_page(driver):
    _page = pages.AccountLifetimeProgressPage(driver)
    _page.click_share_button()


@then('visual check content view on lifetime-share page')
def visual_check_content_view_page_on_lifetime_share_page(driver, context: Context, visual_check):
    _page = pages.AccountLifetimeProgressPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_share_sheet_image()
    visual_check(f'lifttime_share_by_user_{member_type.value}', actual)


# --------- Collected Personal Info ----------
@then('in collected-personal-info page')
def assert_in_collected_personal_info_page(driver):
    _page = pages.AppBrowserPage(driver)
    assert _page.is_in_page()
    assert _page.is_in_collected_personal_info_page()


@then('visual check content view on lifetime-progress page')
def visual_check_content_view_page_on_lifetime_progress_page(driver, context: Context, visual_check):
    _page = pages.AccountLifetimeProgressPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_content_image()
    visual_check(f'lifttime_progress_by_user_{member_type.value}', actual)
