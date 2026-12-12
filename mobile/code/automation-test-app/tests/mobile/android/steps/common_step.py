import time
import allure
from pytest_bdd import given, when, then
from pytest_bdd.parsers import parse
from tests.mobile.android.utils.generate_context import Context
from tests.mobile.android import pages
from selenium.webdriver.support.ui import WebDriverWait
from tests.mobile.android.utils.app_operations import terminate_app, activate_app
from tests.utils.logger import logger


@then('in dialing page')
def common_in_dialing_page(driver):
    assert pages.DialingPage(driver).is_in_page()


@then('in map app')
def common_in_map_app(driver):
    expected_package = 'com.google.android.apps.maps'
    # 最多等待 10 秒，每 0.5 秒检查一次当前 package 是否匹配
    WebDriverWait(driver, 10).until(
        lambda d: d.current_package == expected_package,
        message=f"等待超时，当前 package 为: {driver.current_package}，期望: {expected_package}"
    )


@then(parse('check text [{text}] in page'))
def text_on_page(driver, text):
    page = pages.CommonPage(driver)
    assert page.is_text_in_page(text)


@given('click back button')
@when('click back button')
def click_back_button(driver):
    pages.CommonPage(driver).back()
    time.sleep(1)


@given(parse('sleep [{second:d}] seconds for [{reason}]'))
@when(parse('sleep [{second:d}] seconds for [{reason}]'))
def sleep_for_reason(second: int, reason):
    logger.info(f'sleep [{second}] seconds for [{reason}]')
    time.sleep(second)


@when('scroll up')
def scroll_up(driver):
    _page = pages.CommonPage(driver)
    _page.swipe.swipe_up()


@when('scroll down')
def scroll_down(driver):
    _page = pages.CommonPage(driver)
    _page.swipe.swipe_down()


@when('scroll up to bottom')
def scroll_up_to_bottom(driver):
    _page = pages.CommonPage(driver)
    _page.swipe.swipe_to_bottom()


@when('scroll down to top')
def scroll_down_to_top(driver):
    _page = pages.CommonPage(driver)
    _page.swipe.swipe_to_top()


@when(parse('re-open marriott app [{times:d}] times'))
@when('re-open marriott app')
def reopen_marriott_app(driver, times: int = 1):
    for _ in range(times):
        terminate_app(driver)
        time.sleep(1)
        activate_app(driver)


@when('activate marriott app')
def activate_marriott_app(driver):
    activate_app(driver)


@when('terminate marriott app')
def terminate_marriott_app(driver):
    terminate_app(driver)


@when('click marriott shortcut book')
def click_shortcut_book(driver, context: Context):
    _page = pages.CommonPage(driver)
    _page.long_press_marriott(context)
    _page.click_shortcut_book()
    _page.open_by_app_name(context)


@when('click marriott shortcut trips')
def click_shortcut_trips(driver, context: Context):
    _page = pages.CommonPage(driver)
    _page.long_press_marriott(context)
    _page.click_shortcut_trips()
    _page.open_by_app_name(context)


@when('click marriott shortcut account')
def click_shortcut_account(driver, context: Context):
    _page = pages.CommonPage(driver)
    _page.long_press_marriott(context)
    _page.click_shortcut_account()
    _page.open_by_app_name(context)


@given(parse('add teardown task [{task_name}]'))
@when(parse('add teardown task [{task_name}]'))
@then(parse('add teardown task [{task_name}]'))
def add_teardown_task(driver, context: Context, task_name):
    context.teardown_task.append(task_name)
