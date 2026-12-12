import time

from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
import allure
from pytest_bdd import given, when
from tests.mobile.android.steps.account_steps import in_account_page, find_wish_list_page, go_to_wish_list_page


@when('remove currently wish list')
def remove_current_wish_list(driver, context: Context):
    in_account_page(driver, context)
    find_wish_list_page(driver, context)
    go_to_wish_list_page(driver, context)
    _page = pages.AccountWishListPage(driver)
    for item in context.user_data.wish_list:
        assert _page.find_folder(item.folder_name)
        _page.go_to_detail_page(item.folder_name)
        assert _page.is_detail_displayed(item.folder_name)
        _page.remove_in_detail()
