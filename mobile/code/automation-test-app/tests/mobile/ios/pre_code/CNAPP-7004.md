<!-- jira: CNAPP-7004 | https://marriottcloud.atlassian.net/browse/CNAPP-7004 -->
<!-- test cases: CNAPP-7572 (TC-001) / CNAPP-7573 (TC-002) / CNAPP-7574 (TC-003) -->
<!-- confluence case page: https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4349592827 -->

# CNAPP-7004 — [iOS] Group Booking · Event Landing · Exit & States

## 0. 用例来源与范围

| 项 | 内容 |
|---|---|
| 需求 Story | CNAPP-7004（含 AC1~AC6，本身不是用例文档） |
| 已成型用例 | Confluence 用例页共 25 条（TC-001~TC-025）；Jira 已建 Test Issue 的只有 3 条 |
| 本次自动化落地范围 | **TC-001 / TC-002 / TC-003**（CNAPP-7572 / 7573 / 7574，均为 P0 「Go Back 回首页顶部」） |
| 本次不落地 | TC-004~TC-025：依赖 mock 响应延迟 / `isActive=false` / 飞行模式 / 骨架屏视觉比对 / sold-out 延期能力，需先打通 mock-API 与 ResLink 测试数据，见文末「待人工补充」 |
| 域 | Commerce（Jira label `Commerce`）→ feature 落 `features/commerce/` |
| 用户类型 | TC-001/TC-002 = `@GuestUser`，TC-003 = `@MemberUser`（pytest.ini 已注册） |

## 1. 场景头（Gherkin）

```gherkin
@GuestUser
Scenario: TC-001 Go Back from a single-property active event returns to the top of the Homepage
@GuestUser
Scenario: TC-002 Go Back from a multi-property event with custom content returns to the same Homepage top
@MemberUser
Scenario: TC-003 Go Back after scrolling down the Event Landing Page still lands at the Homepage top
```

## 2. 编号步骤明细（含内联定位符）

### TC-001（CNAPP-7572）单酒店有效活动 → Go Back 回首页顶部

1. App 已启动并停在首页（切 Home tab + 等「查找酒店」主按钮）
   - [locator: `BasePages.HOME_TAB` = accessibility_id `homeTabButton`]
   - [locator: `HomePage.FIND_HOTEL_BUTTON` = ios_predicate `label == "查找酒店" OR name == "primaryButton"`]
2. 打开**单酒店** ResLink deep link（URL 从环境变量读取，禁止写死）
   - [data: env `GROUP_BOOKING_RESLINK_SINGLE_PROPERTY`，mock 活动 id `evt_mock_00000000`]
   - [locator: `<to be confirmed>` deep link 打开方式：`mobile: deepLink` / `driver.get(url)`，真机待验证]
3. 等待活动落地页 header 渲染完成，活动名「Mock 年会 2026」可见
   - [locator: `EventLandingPage.EVENT_NAME_TEXT` = `<to be confirmed>`（语义：header 活动名文本）]
   - [locator: `EventLandingPage.EVENT_DATE_RANGE_TEXT` = `<to be confirmed>`（语义：header 活动日期区间）]
4. 点击 Top Bar 左上角「Go Back」控件
   - [locator: `EventLandingPage.GO_BACK_BUTTON` = `<to be confirmed>`（语义：顶部导航返回按钮）]
5. 断言回到首页：Home tab 选中 + 落地页已出栈 + 首页滚动位置为 0
   - 判据（A2）：`HomePage.FIND_HOTEL_BUTTON` 与问候区在不上滑的情况下可见；`EventLandingPage.GO_BACK_BUTTON` 不再存在
   - [locator: `HomePage.LOCATION_BUTTON` / `HomePage.DATE_BUTTON` 复用，用于确认首页顶部 shop 区域可见]

### TC-002（CNAPP-7573）多酒店 + 自定义内容 → 落点与 TC-001 一致

1. 同 TC-001 步骤 1
2. 打开**多酒店** ResLink deep link
   - [data: env `GROUP_BOOKING_RESLINK_MULTI_PROPERTY`]
3. 等 header 渲染完成
4. 校验活动描述文本可见
   - [locator: `EventLandingPage.EVENT_DESCRIPTION_TEXT` = `<to be confirmed>`]
5. 校验两个自定义链接「议程」「交通」可见
   - [locator: `EventLandingPage.custom_link_locator(text)` = `<to be confirmed>`（按链接文案动态构造谓词）]
6. 校验页内酒店列表 ≥ 2 条
   - [locator: `EventLandingPage.PROPERTY_ROWS` = `<to be confirmed>`（语义：页内酒店行/卡片集合）]
7. 点「Go Back」→ 断言同 TC-001 步骤 5

### TC-003（CNAPP-7574）已登录会员，滚动后 Go Back 仍回首页顶部

1. 以会员身份登录（conftest 按 `@MemberUser` marker 自动完成，账号取 env，CASE_004 / RULE_025）
2. 底部导航点「账户」确认已登录，再点「首页」回到登录态首页
   - [locator: `BasePages.ACCOUNT_TAB` = accessibility_id `accountTabButton`]
   - [locator: `AccountPage.PROFILE_ICON` = accessibility_id `profileButton`（登录态标志）]
   - [locator: `BasePages.HOME_TAB` = accessibility_id `homeTabButton`]
3. 打开多酒店 ResLink deep link，等 header 渲染
4. 在落地页向上滑动直到页内酒店列表触底
   - [gesture: `SwipeHelper.swipe_up(distance≈0.25)` 增量滚动（RULE_015），最多 N 次，底部不再变化即视为触底]
5. 校验滚动后 Top Bar「Go Back」仍可点击
   - [locator: `EventLandingPage.GO_BACK_BUTTON` = `<to be confirmed>`]
6. 点「Go Back」→ 断言回到**登录态**首页顶部（Home tab 选中、offset 0、不恢复先前滚动位置）

## 3. 测试数据（全部为 mock / 虚构，无真实会员信息）

| 数据 | 值 | 来源 |
|---|---|---|
| 单酒店 ResLink | env `GROUP_BOOKING_RESLINK_SINGLE_PROPERTY` | 待活动策划人/开发提供，写入 `.env.ios.lle` |
| 多酒店 ResLink | env `GROUP_BOOKING_RESLINK_MULTI_PROPERTY` | 同上 |
| mock 活动 id | `evt_mock_00000000` | TS mock payload（虚构） |
| mock 活动名 | `Mock 年会 2026` | TS mock payload（虚构） |
| 自定义链接文案 | `议程` / `交通` | 用例页 TC-002（虚构） |
| 会员账号 | env `MEMBER_USER_ACC_NO` / `MEMBER_USER_PWD`（由 conftest + UserType 映射） | `.env.ios.lle`，**不写入代码** |

## 4. 页面与元素定位符缺口清单（交给 to-script 的执行契约）

| 页面 | 状态 | Page Object | 可直接复用的元素/方法 | 缺口 |
|---|---|---|---|---|
| 首页（未登录 `home_page_logged_out`） | **ready** | `pages/home_page.py` → `HomePage` | `FIND_HOTEL_BUTTON`、`LOCATION_BUTTON`、`DATE_BUTTON`、`is_in_page()`、`is_shop_hotel_transit_ui_displayed()`、`close_bottom_pop_up_if_displayed_within_time()`、`switch_to_tab("home")` | 无（page_doc 有 `home_page_logged_out` 42 元素） |
| 首页（登录态 `home_page_logged_in`） | **ready** | 同上 | 同上 + `AccountPage.PROFILE_ICON` 作为登录态判据 | 无（page_doc 有 31 元素） |
| 底部 Tab | **ready** | `pages/base_pages.py` → `BasePages` | `HOME_TAB` / `ACCOUNT_TAB` / `switch_to_tab()` | 无 |
| 账户页登录态判据 | **ready** | `pages/account_page.py` → `AccountPage` | `PROFILE_ICON`、`_already_signed_in()`、`switch_to_home_tab()` | 无 |
| 滑动手势 | **ready** | `tests/mobile/common/swipe_helper.py` → `SwipeHelper` | `swipe_up()` / `swipe_to_element()`（`BasePages.swipe`） | 无 |
| **活动落地页 `event_landing_page`** | **fully missing** | 建议新建 `pages/event_landing_page.py` → `EventLandingPage` | — | **全部待真机采集**：Top Bar「Go Back」按钮、header 活动名、header 日期区间、活动描述、自定义链接（议程/交通）、页内酒店行集合、header 骨架屏、过期/售罄文案区、预订入口、错误页 + Retry 入口 |
| **ResLink deep link 打开能力** | **fully missing** | 同上（`EventLandingPage.open_reslink()`） | — | 框架内无任何 deep link 工具；`mobile: deepLink` / `driver.get()` 两种方式均**未在本项目真机验证过**；且 ResLink 测试 URL 尚未提供 |
| 页内酒店列表触底判据 | **partially missing** | 同上 | — | 需真机确认列表容器与「Book by date」文案锚点，当前用「连续滑动后页面文本不再变化」做温和降级 |

**采集建议**
- `event_landing_page` 无任何现有页面可合并 → **新建** `pages/event_landing_page.py`（类 `EventLandingPage(BasePages)`）。
- 用户本轮选择「先占位，调试阶段再采集」：以上 `<to be confirmed>` 定位符在 `event_landing_page.py` 中以**可替换常量 + 多候选谓词**落地并标注，真机调试首次失败时走 `test-page-elements`（Scenario A）在落地页就地采集，回填常量并重跑。
- `event_landing_page` 同时是**知识库缺口**（37 页 page_doc 中无此页），采集后需补 page_doc 并登记 Page Map & Inventory。

## 5. 待人工补充（必须先解决才能真机跑通）

1. **ResLink 测试链接**：`.env.ios.lle` 需补 `GROUP_BOOKING_RESLINK_SINGLE_PROPERTY` / `GROUP_BOOKING_RESLINK_MULTI_PROPERTY`（由活动策划人或开发提供，禁止写死进代码库）。
2. **Group Booking Epic 开关**：测试环境需确认 Epic 级 feature toggle 已开（本 Story 无独立 flag，TS Q5=B）。
3. **落地页元素采集**：连真机停在活动落地页后走 `test-page-elements` 采集，回填 `EventLandingPage` 中所有 `TODO(CNAPP-7004)` 常量。
4. **deep link 打开方式**：真机确认 `mobile: deepLink` 是否可用（需 `bundleId`），否则改走 Safari + `driver.get()`。
5. **TC-004~TC-025 前置能力**：mock 响应延迟 ≥1s/5s、`isActive=false`/缺省、`ResponseError`/`UserInputError`、飞行模式切换、第二条 ResLink（缓存回归）。当前 `mockAPI` marker 走 `tests/mobile/android/mockAPIs/`，需新增 Group Booking 的 mock 规则后再落这批用例。
