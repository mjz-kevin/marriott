<!-- jira: CNAPP-383 | https://marriottcloud.atlassian.net/browse/CNAPP-383 -->

# CNAPP-383 伪代码（iOS）

- **Jira**: [CNAPP-383](https://marriottcloud.atlassian.net/browse/CNAPP-383) · Issue type `Test` · 优先级 `P1` · 状态 `打开`
- **标题**: Verify ADDRESS LINE 1 and CITY fields are marked as Optional in booking flow for Guest users
- **Labels**: `Archived`, `AutomatedForAndroid`, `AutomatedForiOS`, `Global_APP_CN_Android_Regression`, `Regression`
- **适用范围**: 仅中国大陆（CN domain only）
- **用户类型**: Guest（未登录）→ marker `@GuestUser`（conftest 无用户 marker 时也默认 guest，但显式标注更清晰）
- **Android 同名参考**: `tests/mobile/android/features/commerce/CNAPP-383.feature`（步骤拆分、Examples 结构以其为准）

## 1. Jira 用例原文（Test Case Scenario 字段）

```
***Check this for CN domain only*
Given: Guest user (Not signed-in) tries to make a booking and navigates to Review Reservation page
And:   User taps on Guest Info section to guest info edit page
And:   User will see Address Line 1 & City fields are displayed as Optional choices, UI show as below:
       * Address Line 1: 街道地址（可选）
       * City: 城市（可选）
Then:  User leaves the Address Line 1 & City, and other Optional fields blank, and only fill in the
       Required fields, and taps on Save button
And:   User will be able to go back to Review Reservation screen successfully
And:   User will see there is no Address/City info displaying under Guest Info section
And:   User should be able to continue to complete the booking successfully
```

## 2. 与既有 feature 的差异结论（现状核对）

既有 `tests/mobile/ios/features/commerce/CNAPP-383.feature`（历史提交 82e534d / 7ca620a）只落了「下单到 浏览预订 页」+ 一条
`Then address line and city are marked optional on reservation confirm page`，**页面落点与 Jira 不一致**：

- Jira 要求「点击 宾客信息 入口 → 进入宾客信息编辑页」后再校验「街道地址（可选）/ 城市（可选）」；
- 知识库 [Review Booking (review_booking_page)](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4260331864) 真机采集的 55 个元素里，
  浏览预订页只有 `StaticText 宾客信息`（区块标题，y≈499），**没有**任何「街道地址（可选）」「城市（可选）」文案；
- 因此原断言落在「浏览预订」页上，真机执行预期无法命中（会退化为 swipe 找不到元素而失败）。

详见第 5 节逐条比对表。

## 3. Gherkin 场景头（更新后，与 Android 对齐）

```gherkin
  @GuestUser
  Scenario Outline: Address line and city marked optional in guest info for guest
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] in property list
    When click property name [<property>] in property list
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and rate [<rate>]
    Then in property [<property>] room [<room>] rate [<rate>] reservation confirm page
    Given in reservation confirm page
    When go to guest info on reservation confirm page
    Then in reservation confirm guest info page
    Then address line and city are marked optional on reservation confirm guest info page
    When input required fields only on reservation confirm guest info page
    Then in reservation confirm page
    Then no address and city displayed under guest info section on reservation confirm page
```

## 4. 编号步骤与行内定位符

1. 启动 App 停留首页（guest，未登录；conftest `driver` fixture 默认 `UserType.guest`）
   - [locator: `HomePage.FIND_HOTEL_BUTTON`]（RULE_021：冷启动先等首页稳定元素，不用 sleep）
2. 搜索目的地 `<location>` 并进入酒店列表 — 复用 `home_steps` / `location_steps` 既有步骤
   - [locator: `HomePage.*` + `LocationPage.*`，`PropertyListPage.is_in_page()`]
3. 列表内滚动找到并点击 `<property>` — 复用 `property_list_steps`
   - [locator: `PropertyListPage.*`；RULE_014/015：卡片点击可能需按 rect 坐标 tap + 小幅增量滚动]
4. 酒店详情页 → 进入房型/房价列表 — 复用 `property_detail_steps` / `rate_list_steps`
   - [locator: `PropertyDetailPage.*`、`RateListPage.PROPERTY_DETAIL_BUTTON`]
5. 选择房型 `<room>` 与房价 `<rate>` 并下一步
   - [locator: `RateListPage.select_rate(room_name, rate_name)`：`label == "查看价格"` → `label == "<rate>"` → `label == "选择"`]
6. 到达「浏览预订」（Review Reservation）页，校验酒店/房型/房价三要素
   - [locator: `ReservationConfirmPage.TITLE = label == "浏览预订"`、`ReservationConfirmPage.is_in_page_by_keys()`]
7. **点击「宾客信息」区块进入宾客信息编辑页**
   - [locator: `<待确认>` — 浏览预订页仅采集到 `StaticText 宾客信息`（x=32,y=499,w=72,h=27），无独立 Button；
     预计需按 RULE_014 取 rect 后 `mobile:tap`，且需先 `swipe_to_element` 滚动到可见区]
8. **校验可选字段文案**：`街道地址（可选）`、`城市（可选）`
   - [locator: `<待确认>` — 宾客信息编辑页尚未采集；Android 对应 `街道地址（可选）` / `城市（可选）` 两个 TextView 标题]
   - 断言前按 RULE_008 做文本归一化（去多余空白），全角括号「（）」按真机原文匹配
9. **只填必填项**（电子邮箱 / 名字 / 姓氏 / 手机号），街道地址、街道地址2、城市、省/州、邮编等可选项全部留空，点击「保存」
   - [locator: `<待确认>` — 需采集字段：邮箱 / 名字 / 姓氏 / 区号下拉 / 手机 / 街道地址 / 街道地址2 / 城市 / 省州 / 邮编 / 保存 / 返回]
   - 测试数据按 RULE_011/RULE_025：**不写死真实会员信息**，由环境变量或合成常量提供
     （建议新增 `GUEST_INFO_EMAIL` / `GUEST_INFO_FIRST_NAME` / `GUEST_INFO_LAST_NAME` / `GUEST_INFO_MOBILE`，
     缺失时步骤明确报错提示补 env，不在代码里硬编码）
   - iOS 输入按 RULE_017：逐字符输入 + 读回归一化校验；点保存前按 RULE_024 先收键盘
10. **保存后回到「浏览预订」页**（结果驱动等待，RULE_010）
    - [locator: `ReservationConfirmPage.TITLE = label == "浏览预订"`]
11. **校验「宾客信息」区块下不展示地址/城市信息**
    - [locator: `<待确认>` — 需采集宾客信息区块回填后的摘要文案（姓名/邮箱/手机号展示，地址/城市不展示）]
    - 断言方式：区块内不存在包含「街道」「地址」「城市」的文案（短超时否定判断，RULE_006）
12. （不自动化）继续完成预订
    - Jira 最后一条 AC「continue to complete the booking successfully」在 **Android 同名用例中同样未自动化**
      （Android 停在 `check guest info completed`）。iOS 保持一致：guest 下单还需「添加付款方式」且会在 LLE 产生真实预订，
      本次按 Android 口径不落地；如需覆盖，应单独建用例并在 teardown 取消预订。

## 5. Jira 用例 vs 既有 feature 逐条比对

| # | Jira 用例/AC | 既有 feature 覆盖情况 | 结论 |
| --- | --- | --- | --- |
| 1 | Guest（未登录）走下单流程到 Review Reservation 页 | `Given in home page` → … → `Then in property [...] room [...] rate [...] reservation confirm page` | 已覆盖（但缺 `@GuestUser` 显式标注） |
| 2 | 点击 Guest Info 区块进入宾客信息编辑页 | 无任何步骤 | **遗漏** |
| 3 | 看到 `街道地址（可选）` / `城市（可选）` | 有 `Then address line and city are marked optional on reservation confirm page`，但断言落在「浏览预订」页，不是宾客信息编辑页 | **不一致**（页面落点错误） |
| 4 | 可选项留空、只填必填项、点「保存」 | 无 | **遗漏** |
| 5 | 成功返回 Review Reservation 页 | 无 | **遗漏** |
| 6 | 宾客信息区块下不展示地址/城市 | 无 | **遗漏** |
| 7 | 可继续完成预订 | 无 | 未覆盖（与 Android 一致，刻意不自动化，见第 4 节第 12 条） |
| — | 用户类型：Guest | feature 只有 `@regression`（未在 `tests/pytest.ini` 注册），无用户 marker | **不一致**（已补 `@GuestUser`，保留仓库惯例 `@regression`） |
| — | 房价选择 | Examples 用 `会员房价 灵活退改，`（会员房价），Android guest 用例用 `灵活退改房价` | **可疑**：未登录 guest 一般不可预订会员房价，需真机确认 |

## 6. 页面与元素定位符缺口清单

| 页面 | 状态 | Page Object | 已可用元素 / 待采集元素 |
| --- | --- | --- | --- |
| 首页 Home | ready | `HomePage`（`pages/home_page.py`）+ 知识库 `home_page_logged_out` | `FIND_HOTEL_BUTTON` 等，`home_steps` 已有步骤 |
| 目的地 Destination | ready | `LocationPage` + 知识库 `destination_page` | 既有步骤 `find hotel by location=<location>` |
| 酒店列表 Hotel List | ready | `PropertyListPage` + 知识库 `property_list_page` | `is_in_page()` / 滚动点击酒店，`property_list_steps` 已有 |
| 酒店详情 Property Detail | ready | `PropertyDetailPage` + 知识库 `property_detail_page` | `property_detail_steps` 已有 `go to rate list page` |
| 房价列表 Room List / Rate | ready | `RateListPage.select_rate()` + 知识库 `room_list_page` / `room_rate_expanded` | `PROPERTY_DETAIL_BUTTON`、`查看价格`、`选择` |
| 浏览预订 Review Reservation | **部分缺失** | `ReservationConfirmPage` + 知识库 `review_booking_page` | 已有：`TITLE`、`is_in_page_by_keys()`、`RESERVATION_BUTTON`；<br>**待采集**：宾客信息入口（仅有 `StaticText 宾客信息`，需可点击 rect/坐标方案）、宾客信息区块回填后的摘要文案（用于「不展示地址/城市」断言） |
| 宾客信息编辑页 Guest Info | **完全缺失** | 无（建议新建 `pages/reservation_confirm_guest_info_page.py` → `ReservationConfirmGuestInfoPage`） | **待采集**：页面标题「宾客信息」、返回、保存、电子邮箱、名字、姓氏、国家/地区代码、手机号、国家/地区、街道地址、街道地址2、城市、省/州、邮编，以及 `街道地址（可选）`/`城市（可选）` 两个标题文案 |

**知识库层缺口**：[iOS Page Map & Inventory](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)
的 Page Inventory 中 `review_booking_page` 的子页面只有 Add Card / Room Detail / Room Preference，**没有 Guest Info 页**，
需要用 `test-page-elements` 真机采集后新增 page_doc 并在导航页 2/3 节登记。

**采集建议**：
1. 真机停留「浏览预订」页 → 采集宾客信息入口与区块摘要文案，合并进 `ReservationConfirmPage`；
2. 点进「宾客信息」编辑页 → 整页采集，新建 `ReservationConfirmGuestInfoPage`；
3. 采集完回填本文件第 4 节的 `<待确认>`，再进入 `test-case-to-script` 落 step/page。

## 7. 待落地的 step（下一阶段 test-case-to-script）

| 新增 step 句子 | 落点文件 | 依赖 |
| --- | --- | --- |
| `When go to guest info on reservation confirm page` | `steps/reservation_confirm_steps.py` | `ReservationConfirmPage.go_to_guest_info()` |
| `Then in reservation confirm guest info page` | 新建 `steps/reservation_confirm_guest_info_steps.py` | `ReservationConfirmGuestInfoPage.is_in_page()` |
| `Then address line and city are marked optional on reservation confirm guest info page` | 同上 | 可选字段标题文案定位符 |
| `When input required fields only on reservation confirm guest info page` | 同上 | 必填项输入 + 保存（env 提供合成测试数据） |
| `Then no address and city displayed under guest info section on reservation confirm page` | `steps/reservation_confirm_steps.py` | 宾客信息区块摘要文案定位符 |

已存在可直接复用：`in reservation confirm page`（`@given/@then` 均已注册）、
`in property [...] room [...] rate [...] reservation confirm page`。

> 注：既有 step `Then address line and city are marked optional on reservation confirm page`
> 仍被 `CNAPP-381`（会员场景）使用，本次**不删除**该 step 定义；但 CNAPP-381 同样存在「断言落在浏览预订页」的同类问题，
> 建议单独跟进。
