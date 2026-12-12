from pytest_bdd import given, then, when, parsers

from .base_steps import BaseSteps
from ..pages.account_page import AccountPage
from ..pages.event_landing_page import EventLandingPage
from ..pages.home_page import HomePage


@given("the signed in homepage is displayed")
@when("the signed in homepage is displayed")
@then("the signed in homepage is displayed")
def the_signed_in_homepage_is_displayed(driver):
    """先在账户 tab 确认登录态，再回到首页（CNAPP-7574 步骤 1）。

    登录动作本身由 conftest 按 @MemberUser marker 完成，账号取自环境变量。
    """
    account = AccountPage(driver)
    account.switch_to_tab("account")
    assert account._already_signed_in(timeout=10), (
        "账户页未显示登录态标志，请确认 @MemberUser 对应的环境变量账号"
        "（MEMBER_USER_ACC_NO / MEMBER_USER_PWD）已在 .env.ios.lle 配置并登录成功"
    )
    account.switch_to_home_tab()
    home = HomePage(driver)
    home.close_bottom_pop_up_if_displayed_within_time(wait_time=3)
    assert home.is_in_page(), "登录态首页未显示"


@when("open the single property reslink event landing page")
def open_single_property_reslink(driver):
    page = EventLandingPage(driver)
    page.open_reslink(EventLandingPage.SINGLE_PROPERTY_RESLINK_ENV)


@when("open the multi property reslink event landing page")
def open_multi_property_reslink(driver):
    page = EventLandingPage(driver)
    page.open_reslink(EventLandingPage.MULTI_PROPERTY_RESLINK_ENV)


@given("the event landing header is rendered")
@when("the event landing header is rendered")
@then("the event landing header is rendered")
def the_event_landing_header_is_rendered(driver):
    page = EventLandingPage(driver)
    assert page.wait_for_header_rendered(), (
        "活动落地页 header 未完成渲染（骨架屏未被替换）；"
        "若为定位符未命中，请走 test-page-elements 采集 event_landing_page"
    )


@then("the event landing description block is displayed")
def the_event_landing_description_block_is_displayed(driver):
    page = EventLandingPage(driver)
    assert page.is_description_displayed(), (
        "活动描述区块未显示；定位符为占位实现，"
        "请走 test-page-elements 采集后回填 EVENT_DESCRIPTION_TEXT"
    )


@then(parsers.parse("the event landing custom links [{link_texts}] are displayed"))
def the_event_landing_custom_links_are_displayed(driver, link_texts):
    expected = [text.strip() for text in link_texts.split(",") if text.strip()]
    page = EventLandingPage(driver)
    missing = page.are_custom_links_displayed(expected)
    assert not missing, f"以下自定义链接未显示: {missing}（期望: {expected}）"


@then(
    parsers.parse(
        "the event landing property list shows at least {expected_count:d} properties"
    )
)
def the_event_landing_property_list_shows_at_least(driver, expected_count):
    page = EventLandingPage(driver)
    actual = page.count_property_rows()
    assert actual >= expected_count, (
        f"页内酒店列表只有 {actual} 条，期望至少 {expected_count} 条；"
        "若为定位符未命中，请走 test-page-elements 采集 PROPERTY_ROWS"
    )


@when("scroll the event landing page to the bottom of the property list")
def scroll_event_landing_to_bottom(driver):
    page = EventLandingPage(driver)
    page.scroll_to_bottom_of_property_list()


@then("the event landing go back control is still reachable")
def the_event_landing_go_back_control_is_still_reachable(driver):
    page = EventLandingPage(driver)
    assert page.is_go_back_reachable(), "滚动后 Top Bar「Go Back」控件不可点击"


@when("tap the event landing go back control")
def tap_the_event_landing_go_back_control(driver):
    page = EventLandingPage(driver)
    page.tap_go_back()


@then("the app returns to the homepage top")
def the_app_returns_to_the_homepage_top(driver):
    page = EventLandingPage(driver)
    assert page.is_back_at_homepage_top(), (
        "未回到首页顶部：需满足 Home tab 选中、活动落地页已出栈、"
        "首页滚动位置为 0（查找酒店/目的地/日期区域无需上滑即可见）"
    )


@then("the app returns to the signed in homepage top")
def the_app_returns_to_the_signed_in_homepage_top(driver):
    page = EventLandingPage(driver)
    page.wait_for_homepage_settled()
    assert page.is_back_at_homepage_top(), "未回到登录态首页顶部"
    # 登录态校验放在首页落点确认之后，避免切 tab 影响「Home tab 选中」判据
    account = AccountPage(driver)
    account.switch_to_tab("account")
    assert account._already_signed_in(timeout=10), "返回首页后登录态丢失"
    account.switch_to_home_tab()


class EventLandingSteps(BaseSteps):
    def __init__(self):
        super().__init__()
