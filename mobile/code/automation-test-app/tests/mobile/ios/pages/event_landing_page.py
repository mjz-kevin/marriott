"""Group Booking ResLink Event Landing Page (CNAPP-7004).

⚠️ 本页面在 iOS 页面元素知识库（37 页 page_doc）中**尚未采集**，用例页已将
`event_landing_page` 整页标为 fully missing。下面所有带 `TODO(CNAPP-7004)` 的
定位符都是按「语义 + 多候选谓词」写的占位实现，需在真机停留于活动落地页后，
走 `test-page-elements`（Scenario A）采集并回填，再重跑用例。
"""

import os

from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from .base_pages import BasePages
from .home_page import HomePage


class EventLandingPage(BasePages):
    # ------------------------------------------------------------------
    # Top Bar
    # ------------------------------------------------------------------
    # TODO(CNAPP-7004): 真机采集后回填 Top Bar 返回控件的稳定 accessibility_id。
    GO_BACK_BUTTON = (
        AppiumBy.IOS_PREDICATE,
        'type == "XCUIElementTypeButton" AND '
        '(name == "backButton" OR name == "navigationBackButton" '
        'OR label == "返回" OR name == "返回")',
    )
    # ⚠️ 不要在这里加「导航栏第一个按钮」这类结构兜底
    # （曾有 **/XCUIElementTypeNavigationBar/**/XCUIElementTypeButton[1]）：
    # click_any 会真的点下去，而导航栏首个按钮不保证是返回（可能是关闭/分享），
    # 既违反 RULE_003（脆弱层级）又会踩 RULE_007（误读控件语义点错）。
    GO_BACK_LOCATORS = (
        (AppiumBy.ACCESSIBILITY_ID, "backButton"),
        GO_BACK_BUTTON,
    )

    # ------------------------------------------------------------------
    # Header（成功态）
    # ------------------------------------------------------------------
    # TODO(CNAPP-7004): 活动名文本，真机采集后换成稳定 name。
    EVENT_NAME_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'type == "XCUIElementTypeStaticText" AND '
        '(name == "eventName" OR name == "eventTitle")',
    )
    # TODO(CNAPP-7004): 活动日期区间文本（含「月」或「-」的日期行）。
    EVENT_DATE_RANGE_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'type == "XCUIElementTypeStaticText" AND '
        '(name == "eventDateRange" OR name == "eventDate" '
        'OR label CONTAINS "月")',
    )
    # TODO(CNAPP-7004): 活动描述区块。
    EVENT_DESCRIPTION_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'type == "XCUIElementTypeStaticText" AND '
        '(name == "eventDescription" OR name == "eventDescriptionText")',
    )
    # TODO(CNAPP-7004): header 骨架屏占位块（Loading 态，TC-004/017/020 用）。
    HEADER_SKELETON = (
        AppiumBy.IOS_PREDICATE,
        'name CONTAINS "skeleton" OR name CONTAINS "Skeleton"',
    )

    # ------------------------------------------------------------------
    # 页内酒店列表
    # ------------------------------------------------------------------
    # TODO(CNAPP-7004): 页内酒店行集合，真机采集后换成列表 cell 的稳定结构。
    # ⚠️ 下面这个 XPath 很宽（任意含文本的 Cell 都会命中），采集前**只能用于失败定位，
    # 不能作为「酒店数量 ≥ N」的可信判据** —— 它在很多页面都能凑出 ≥2 条，
    # 会把 TC-002 判成假通过。采集后必须换成带页面锚点的精确结构。
    PROPERTY_ROWS_IS_PLACEHOLDER = True
    PROPERTY_ROWS = (
        AppiumBy.XPATH,
        '//XCUIElementTypeOther[.//XCUIElementTypeStaticText'
        '[@name="eventPropertyName"]]',
    )

    # ------------------------------------------------------------------
    # 终态文案（本次不落地用例，仅先登记常量，供 TC-005/010/016/018/019 复用）
    # ------------------------------------------------------------------
    EXPIRED_PRIMARY_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'label == "活动已结束预订" OR name == "活动已结束预订"',
    )
    EXPIRED_SECONDARY_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'label == "如有需要，请联系活动策划人" '
        'OR name == "如有需要，请联系活动策划人"',
    )
    SOLD_OUT_PRIMARY_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'label == "没有空房" OR name == "没有空房"',
    )
    SOLD_OUT_SECONDARY_TEXT = (
        AppiumBy.IOS_PREDICATE,
        'label == "若调整日期后仍无空房，请联系活动策划人" '
        'OR name == "若调整日期后仍无空房，请联系活动策划人"',
    )

    # ------------------------------------------------------------------
    # ResLink 测试链接：只允许来自环境变量，禁止写死进代码库
    # ------------------------------------------------------------------
    SINGLE_PROPERTY_RESLINK_ENV = "GROUP_BOOKING_RESLINK_SINGLE_PROPERTY"
    MULTI_PROPERTY_RESLINK_ENV = "GROUP_BOOKING_RESLINK_MULTI_PROPERTY"

    def __init__(self, driver):
        super().__init__(driver)

    # ------------------------------------------------------------------
    # 入口：打开 ResLink deep link
    # ------------------------------------------------------------------
    @staticmethod
    def get_reslink_from_env(env_key: str) -> str:
        url = (os.getenv(env_key) or "").strip()
        assert url, (
            f"缺少 ResLink 测试链接：请在 config/env/.env.ios.lle 中补充 {env_key}="
            "<活动策划人/开发提供的 ResLink>（禁止写死进代码库）"
        )
        return url

    def open_reslink(self, env_key: str, timeout: int = 30) -> None:
        """打开 ResLink deep link 并等待活动落地页出现。

        ⚠️ TODO(CNAPP-7004): 本项目此前没有任何 deep link 能力，
        `mobile: deepLink` 与 `driver.get()` 两种方式都**未在真机验证过**，
        调试阶段若两条路径都失败，需与开发确认 ResLink 的唤起方式（BranchIO）。
        """
        url = self.get_reslink_from_env(env_key)
        bundle_id = os.getenv("BUNDLE_ID")
        logger.info(f"open reslink deep link via env {env_key}")

        opened = False
        try:
            self.driver.execute_script(
                "mobile: deepLink", {"url": url, "bundleId": bundle_id}
            )
            opened = True
        except Exception as exc:  # pragma: no cover - 真机行为待验证
            logger.warning(f"mobile: deepLink failed, fallback to driver.get: {exc}")
            try:
                self.driver.get(url)
                opened = True
            except Exception as exc2:
                logger.error(f"driver.get(reslink) also failed: {exc2}")

        assert opened, (
            "无法通过 deep link 打开 ResLink 活动落地页，"
            "请确认 ResLink 唤起方式（mobile: deepLink / Safari）与 Epic feature toggle"
        )
        assert self.is_in_page(timeout=timeout), (
            "ResLink 已唤起，但活动落地页未出现（Top Bar 返回控件/活动名均未找到）；"
            "若定位符未命中请走 test-page-elements 采集 event_landing_page"
        )

    # ------------------------------------------------------------------
    # 页面状态判断
    # ------------------------------------------------------------------
    def is_in_page(self, timeout: int = 20) -> bool:
        """落地页出现判据：Top Bar 返回控件或 header 活动名任一可见。

        判断类方法用短超时逐个探测（RULE_006），避免 N 个候选串行等满长超时。
        """
        probe_timeout = max(2, min(5, timeout // len(self.GO_BACK_LOCATORS) + 1))
        for locator in (*self.GO_BACK_LOCATORS, self.EVENT_NAME_TEXT):
            if self.is_element_displayed(
                locator, timeout=probe_timeout, name="check event landing page"
            ):
                return True
        return False

    def wait_for_header_rendered(self, timeout: int = 30) -> bool:
        """等待骨架屏被真实 header 替换：活动名渲染出来（日期区间为辅助判据）。

        ⚠️ 这里**故意不做「骨架屏消失即算渲染完成」的降级**：
        HEADER_SKELETON 同样是未采集的占位定位符，必然匹配不到，
        `not is_element_displayed(skeleton)` 会恒为 True —— 那会让本步骤
        在什么都没验证的情况下永远通过（假绿），比直接失败危险得多。
        定位符未命中就明确失败，由调用方给出「去采集」的指引。
        """
        name_el = self.wait_until_displayed(
            self.EVENT_NAME_TEXT, timeout=timeout, name="event landing event name"
        )
        if name_el is None:
            logger.error(
                "event landing header event name not matched "
                "(locator is still a TODO(CNAPP-7004) placeholder)"
            )
            return False
        # 日期区间是辅助判据：命不中只告警，不否决 header 已渲染
        if not self.is_element_displayed(
            self.EVENT_DATE_RANGE_TEXT, timeout=5, name="event landing date range"
        ):
            logger.warning(
                "event date range locator not matched (TODO CNAPP-7004); "
                "header considered rendered because the event name is visible"
            )
        return True

    def get_event_name(self) -> str:
        el = self.wait_until_displayed(
            self.EVENT_NAME_TEXT, timeout=20, name="event landing event name"
        )
        if el is None:
            return ""
        raw = el.get_attribute("label") or el.get_attribute("name") or el.text or ""
        # RULE_008：断言前做文本归一化，避免渲染空白导致等值失败
        return " ".join(raw.split())

    def is_description_displayed(self, timeout: int = 10) -> bool:
        return self.is_element_displayed(
            self.EVENT_DESCRIPTION_TEXT,
            timeout=timeout,
            name="event landing description block",
        )

    @staticmethod
    def custom_link_locator(link_text: str):
        """按链接文案动态构造定位符（自定义链接文案由活动数据决定）。"""
        safe_text = link_text.strip()
        return (
            AppiumBy.IOS_PREDICATE,
            f'label == "{safe_text}" OR name == "{safe_text}"',
        )

    def are_custom_links_displayed(self, link_texts, timeout: int = 10) -> list:
        """返回未找到的自定义链接文案列表（空列表 = 全部可见）。"""
        missing = []
        for text in link_texts:
            if not self.is_element_displayed(
                self.custom_link_locator(text),
                timeout=timeout,
                name=f"event landing custom link [{text}]",
            ):
                missing.append(text)
        return missing

    def count_property_rows(self) -> int:
        try:
            rows = self.driver.find_elements(*self.PROPERTY_ROWS)
        except Exception as exc:
            logger.warning(f"count property rows failed: {exc}")
            return 0
        return len(rows)

    # ------------------------------------------------------------------
    # 手势
    # ------------------------------------------------------------------
    def scroll_to_bottom_of_property_list(self, max_swipes: int = 8) -> None:
        """增量向上滑动（RULE_015，0.25 屏小步），页面内容不再变化即视为触底。

        ⚠️ 触底判据为「连续两次 page_source 完全一致」的温和降级实现
        （与既有 SwipeHelper.swipe_to_bottom 同口径，但不引入 time.sleep，RULE_001）。
        待真机采集到列表底部锚点（如「Book by date」文案）后替换为元素判据。
        注意不要用 len(page_source) 当签名：长度相同但内容不同会被误判成触底。
        """
        previous_source = None
        for index in range(max_swipes):
            try:
                current_source = self.driver.page_source
            except Exception as exc:
                logger.warning(f"read page source failed: {exc}")
                current_source = None
            if current_source is not None and current_source == previous_source:
                logger.info(f"reached bottom of property list after {index} swipes")
                return
            previous_source = current_source
            self.swipe.swipe_up(distance=0.25)
        logger.info(f"stopped scrolling after {max_swipes} swipes")

    # ------------------------------------------------------------------
    # 退出
    # ------------------------------------------------------------------
    def is_go_back_reachable(self, timeout: int = 10) -> bool:
        for locator in self.GO_BACK_LOCATORS:
            if self.wait_until_clickable(
                locator, timeout=max(3, timeout // 3), name="event landing go back"
            ):
                return True
        return False

    def tap_go_back(self) -> None:
        assert self.click_any(
            self.GO_BACK_LOCATORS, timeout=10, name="tap event landing go back"
        ), (
            "未能点击活动落地页 Top Bar「Go Back」控件；"
            "定位符为占位实现，请走 test-page-elements 采集后回填 GO_BACK_LOCATORS"
        )

    # ------------------------------------------------------------------
    # 退出后的首页落点校验（复用 HomePage，不修改既有页面对象）
    # ------------------------------------------------------------------
    def is_back_at_homepage_top(self, timeout: int = 20) -> bool:
        """A2 判据：Home tab 选中 + 落地页已出栈 + 首页滚动位置为 0。

        滚动位置 0 的可观测判据 = 不做任何上滑的情况下，首页顶部 shop 区域
        （查找酒店按钮 / 目的地 / 日期）直接可见。

        以「首页稳定元素出现」为强成功判据（RULE_010），不依赖「落地页控件消失」
        这类弱判据 —— 后者当前基于未采集的占位定位符，恒为「已消失」，
        单独使用会造成假通过，因此只作为补充日志而不作为唯一依据。
        """
        home = HomePage(self.driver)
        if not home.is_element_displayed(
            HomePage.FIND_HOTEL_BUTTON, timeout=timeout, name="homepage find hotel"
        ):
            logger.error("homepage find hotel button not visible after go back")
            return False
        # 落地页出栈的补充校验（短超时，RULE_006）；占位定位符阶段必然为「已消失」，
        # 采集回填后才具备真正的否决力。
        if self.is_element_displayed(
            self.EVENT_NAME_TEXT, timeout=3, name="event landing still on screen"
        ):
            logger.error("event landing page is still on screen after go back")
            return False
        return home.is_shop_hotel_transit_ui_displayed()

    def wait_for_homepage_settled(self, timeout: int = 15) -> None:
        """登录态冷启动/转场可能有开屏遮挡，先关可关闭弹层再等首页稳定（RULE_021）。"""
        home = HomePage(self.driver)
        home.close_bottom_pop_up_if_displayed_within_time(wait_time=3)
        home.wait_until_clickable(
            HomePage.FIND_HOTEL_BUTTON, timeout=timeout, name="wait homepage settled"
        )
