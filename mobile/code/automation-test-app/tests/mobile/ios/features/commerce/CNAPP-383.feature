# -*- coding: utf-8 -*-
# jira: CNAPP-383 | https://marriottcloud.atlassian.net/browse/CNAPP-383
# android reference: tests/mobile/android/features/commerce/CNAPP-383.feature
# pre_code: tests/mobile/ios/pre_code/CNAPP-383.md
Feature: Optional address fields for guest users
  Jira: CNAPP-383
  CN domain only: guest booking flow shows ADDRESS LINE 1 and CITY as optional in guest info,
  saving with them blank returns to review reservation without address/city under guest info

  @GuestUser @regression
  Scenario Outline: Address line and city marked optional in guest info for guest
    # 未登录（guest）停在首页
    Given in home page
    # 按目的地搜索酒店
    When find hotel by location=<location>
    # 进入酒店列表页
    Then the property list page is displayed
    # 列表内滚动找到目标酒店
    Given scroll down to find hotel [<property>] in property list
    # 点击酒店名进入详情
    When click property name [<property>] in property list
    # 到达酒店详情页
    Then in property [<property>] detail page
    # 停在酒店详情页
    Given in property detail page
    # 进入房型/房价列表
    When go to rate list page
    # 到达该酒店的房价列表页
    Then in [<property>] rate list page
    # 停在房价列表页
    Given in rate list page
    # 选择房型与房价并下一步
    When select room [<room>] and rate [<rate>]
    # 到达「浏览预订」(Review Reservation) 页
    Then in property [<property>] room [<room>] rate [<rate>] reservation confirm page
    # 停在「浏览预订」页
    Given in reservation confirm page
    # 点击「宾客信息」区块进入宾客信息编辑页
    When go to guest info on reservation confirm page
    # 到达宾客信息编辑页
    Then in reservation confirm guest info page
    # 校验「街道地址（可选）」「城市（可选）」两个可选字段文案
    Then address line and city are marked optional on reservation confirm guest info page
    # 可选项（街道地址/城市等）全部留空，只填必填项后点「保存」
    When input required fields only on reservation confirm guest info page
    # 成功返回「浏览预订」页
    Then in reservation confirm page
    # 宾客信息区块下不展示地址/城市信息
    Then no address and city displayed under guest info section on reservation confirm page

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
# 备选数据（待真机确认）：未登录 guest 可能无法预订「会员房价」，Android 同名用例用的是非会员房价「灵活退改房价」
#      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 灵活退改房价       |
