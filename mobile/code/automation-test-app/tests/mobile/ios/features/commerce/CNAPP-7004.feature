# -*- coding: utf-8 -*-
# jira: CNAPP-7004 | https://marriottcloud.atlassian.net/browse/CNAPP-7004
# test cases: CNAPP-7572 (TC-001) / CNAPP-7573 (TC-002) / CNAPP-7574 (TC-003)
Feature: Group Booking Event Landing Exit
  Jira: CNAPP-7004
  Go Back from the ResLink Event Landing Page always returns to the top of the Homepage

  @GuestUser
  Scenario: TC-001 Go Back from a single-property active event returns to the Homepage top
    # 停在未登录首页
    Given in home page
    # 打开单酒店 ResLink deep link（URL 取自环境变量）
    When open the single property reslink event landing page
    # 等待 header 渲染出活动名与日期
    Then the event landing header is rendered
    # 点击 Top Bar「Go Back」
    When tap the event landing go back control
    # 回到首页顶部（Home tab 选中、滚动位置 0、落地页已出栈）
    Then the app returns to the homepage top

  @GuestUser
  Scenario: TC-002 Go Back from a multi-property event with custom content returns to the same Homepage top
    # 停在未登录首页
    Given in home page
    # 打开多酒店 ResLink deep link
    When open the multi property reslink event landing page
    # 等待 header 渲染出活动名与日期
    Then the event landing header is rendered
    # 活动描述区块可见
    Then the event landing description block is displayed
    # 两个自定义链接可见
    Then the event landing custom links [议程,交通] are displayed
    # 页内酒店列表至少 2 条
    Then the event landing property list shows at least 2 properties
    # 点击 Top Bar「Go Back」
    When tap the event landing go back control
    # 落点与 TC-001 完全一致
    Then the app returns to the homepage top

  @MemberUser
  Scenario: TC-003 Go Back after scrolling down the Event Landing Page still lands at the Homepage top
    # 确认会员登录态后回到登录态首页
    Given the signed in homepage is displayed
    # 打开多酒店 ResLink deep link
    When open the multi property reslink event landing page
    # 等待 header 渲染出活动名与日期
    Then the event landing header is rendered
    # 向上滑动直到页内酒店列表触底
    When scroll the event landing page to the bottom of the property list
    # 滚动后返回控件仍可点击
    Then the event landing go back control is still reachable
    # 点击 Top Bar「Go Back」
    When tap the event landing go back control
    # 回到登录态首页顶部，不恢复之前的滚动位置
    Then the app returns to the signed in homepage top
