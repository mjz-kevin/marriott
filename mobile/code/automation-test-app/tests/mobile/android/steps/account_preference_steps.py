from pytest_bdd import then, given, when
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context, WishData
from tests.mobile.android import pages
from tests.mobile.common import user_type
from tests.mobile.common.user_type import UserType


@given("in account-preference page")
@then("in account-preference page")
def assert_in_account_preference_page(driver, context: Context):
    _page = pages.AccountPreferencePage(driver)
    assert _page.is_in_page()
    if context.user_info.user_type == UserType.ambassador_user:
        assert _page.is_ambassador_preference_displayed()


@when('go to interests&passions page on account-preference page')
def go_to_interests_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_interest_page()


@when('go to food&beverage page on account-preference page')
def go_to_food_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_food_page()


@when('go to room-preference page on account-preference page')
def go_to_room_preference_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_room_page()


@when('go to earn&reward page on account-preference page')
def go_to_reward_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_reward_page()


@when('go to communication page on account-preference page')
def go_to_communication_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_communication_page()


@when('go to folio-delivery page on account-preference page')
def go_to_folio_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_folio_page()


@when('go to ambassador-preference page on account-preference page')
def go_to_ambassador_preference_page(driver):
    _page = pages.AccountPreferencePage(driver)
    _page.go_to_ambassador_preference_page()


@then('visual check on account-preference page')
def visual_check_page_on_account_preference_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferencePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    if member_type == UserType.ambassador_user:
        file_name = 'ambassador'
    else:
        file_name = 'non-ambassador'
    actual = _page.get_screen_image()
    visual_check(f'account_preference_{file_name}', actual)


# ---- Interests and Passions-----
@then('in interests&passions page')
def in_interests_page(driver, context):
    _page = pages.AccountPreferenceInterestPage(driver)
    assert _page.is_in_page()


@when('go to spa page on interests&passions page')
def go_to_spa_page(driver):
    _page = pages.AccountPreferenceInterestPage(driver)
    _page.go_to_spa_page()


@when('go to golf page on interests&passions page')
def go_to_golf_page(driver):
    _page = pages.AccountPreferenceInterestPage(driver)
    _page.go_to_golf_page()


@when('go to activity page on interests&passions page')
def go_to_activity_page(driver):
    _page = pages.AccountPreferenceInterestPage(driver)
    _page.go_to_activity_page()


@when('go to fitness page on interests&passions page')
def go_to_fitness_page(driver):
    _page = pages.AccountPreferenceInterestPage(driver)
    _page.go_to_fitness_page()


# ---- Interest Spa ----
@then('in interests-spa page')
def in_interests_spa_page(driver, context):
    _page = pages.AccountPreferenceInterestSpaPage(driver)
    assert _page.is_in_page()


@then('visual check on interests-spa page')
def visual_check_on_interests_spa_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceInterestSpaPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'interests_spa_by_user_{member_type.value}', actual)


# ---- Interest Golf ----
@then('in interests-golf page')
def in_interests_golf_page(driver, context):
    _page = pages.AccountPreferenceInterestGolfPage(driver)
    assert _page.is_in_page()


@then('visual check on interests-golf page')
def visual_check_on_interests_golf_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceInterestGolfPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'interests_golf_by_user_{member_type.value}', actual)


# ---- Interest Activity ----
@then('in interests-activity page')
def in_interests_activity_page(driver, context):
    _page = pages.AccountPreferenceInterestActivityPage(driver)
    assert _page.is_in_page()


@then('visual check on interests-activity page')
def visual_check_on_interests_activity_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceInterestActivityPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'interests_activity_by_user_{member_type.value}', actual)


# ---- Interest Fitness ----
@then('in interests-fitness page')
def in_interests_fitness_page(driver, context):
    _page = pages.AccountPreferenceInterestFitnessPage(driver)
    assert _page.is_in_page()


@then('visual check on interests-fitness page')
def visual_check_on_interests_fitness_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceInterestFitnessPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'interests_fitness_by_user_{member_type.value}', actual)


# ---- Food and Beverage-----
@then('in food&beverage page')
def in_food_beverage_page(driver, context):
    _page = pages.AccountPreferenceFoodPage(driver)
    assert _page.is_in_page()


@when('go to food page on food&beverage page')
def go_to_food_page_on_food_and_beverage_page(driver):
    _page = pages.AccountPreferenceFoodPage(driver)
    _page.go_to_food_page()


@when('go to dietary page on food&beverage page')
def go_to_dietary_page(driver):
    _page = pages.AccountPreferenceFoodPage(driver)
    _page.go_to_dietary_page()


@when('go to beverage page on food&beverage page')
def go_to_beverage_page(driver):
    _page = pages.AccountPreferenceFoodPage(driver)
    _page.go_to_beverage_page()


@when('go to wine page on food&beverage page')
def go_to_wine_page(driver):
    _page = pages.AccountPreferenceFoodPage(driver)
    _page.go_to_wine_page()


# ---- Food&Beverage Food ----
@then('in food&beverage-food page')
def in_food_food_page(driver, context):
    _page = pages.AccountPreferenceFoodFoodPage(driver)
    assert _page.is_in_page()


@then('visual check on food&beverage-food page')
def visual_check_on_food_food_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceFoodFoodPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'food&beverage_food_by_user_{member_type.value}', actual)


# ---- Food&Beverage Dietary ----
@then('in food&beverage-dietary page')
def in_food_dietary_page(driver, context):
    _page = pages.AccountPreferenceFoodDietaryPage(driver)
    assert _page.is_in_page()


@then('visual check on food&beverage-dietary page')
def visual_check_on_food_dietary_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceFoodDietaryPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'food&beverage_dietary_by_user_{member_type.value}', actual)


# ---- Food&Beverage Beverage ----
@then('in food&beverage-beverage page')
def in_food_beverage_page(driver, context):
    _page = pages.AccountPreferenceFoodBeveragePage(driver)
    assert _page.is_in_page()


@then('visual check on food&beverage-beverage page')
def visual_check_on_food_beverage_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceFoodBeveragePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'food&beverage_beverage_by_user_{member_type.value}', actual)


# ---- Food&Beverage Wine ----
@then('in food&beverage-wine page')
def in_food_wine_page(driver, context):
    _page = pages.AccountPreferenceFoodWinePage(driver)
    assert _page.is_in_page()


@then('visual check on food&beverage-wine page')
def visual_check_on_food_wine_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceFoodWinePage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'food&beverage_wine_by_user_{member_type.value}', actual)


# ---- Room Preference----
@then('in room-preference page')
def in_room_preference_page(driver, context):
    _page = pages.AccountPreferenceRoomPage(driver)
    assert _page.is_in_page()


@then('visual check on room-preference page')
def visual_check_on_room_preference_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceRoomPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'room_preference_by_user_{member_type.value}', actual)


@when('request feather-free room and Extra feather pillows on room-preference page')
def request_feather_free_room_page(driver, context, visual_check):
    _page = pages.AccountPreferenceRoomPage(driver)
    _page.select_feather_free_room(visual_check, switch_on=True)
    _page.select_feather_free_pillow()
    _page.click_save_button()


@then('check error message displayed on room-preference page')
def check_error_message_displayed_on_room_preference_page(driver, context):
    _page = pages.AccountPreferenceRoomPage(driver)
    assert _page.is_error_message_for_feather_display()


# ---- Earn&Reward Preference ----
@then('in earn&reward-preference page')
def in_reward_preference_page(driver, context):
    _page = pages.AccountPreferenceRewardPage(driver)
    assert _page.is_in_page()


@then('visual check earn&reward-preference page')
def visual_check_on_reward_preference_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceRewardPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'earn&reward_preference_by_user_{member_type.value}', actual)


# ---- Communication Preference ----
@then('in communication-preference page')
def in_communication_preference_page(driver, context):
    _page = pages.AccountPreferenceCommunicationPage(driver)
    assert _page.is_in_page()


@then('visual check communication-preference page')
def visual_check_on_communication_preference_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceCommunicationPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual_top = _page.get_image_at_the_top()
    visual_check(f'communication_preference_at_top_by_user_{member_type.value}', actual_top)
    actual_bottom = _page.get_image_at_the_bottom()
    visual_check(f'communication_preference_at_bottom_by_user_{member_type.value}', actual_bottom)


# ---- Folio Delivery Preference ----
@then('in folio-delivery-preference page')
def in_folio_preference_page(driver, context):
    _page = pages.AccountPreferenceFolioPage(driver)
    assert _page.is_in_page()


@then('visual check folio-delivery-preference page')
def visual_check_on_folio_preference_page(driver, context: Context, visual_check):
    _page = pages.AccountPreferenceFolioPage(driver)
    member_type = context.user_info.user_type
    assert member_type
    actual = _page.get_screen_image()
    visual_check(f'folio_delivery_preference_by_user_{member_type.value}', actual)
