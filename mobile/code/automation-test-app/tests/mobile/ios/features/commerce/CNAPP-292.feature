# -*- coding: utf-8 -*-
Feature: Booking using FNA
  Jira: CNAPP-292
  Aligned with APP-6734: apply FNA on review reservation and complete booking

  @MemberUser @regression
  Scenario Outline: Complete booking using FNA on redemption stay
    Given in home page
    When select special rates 使用积分 on home page
    And find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] in property list
    When click property name [<property>] in property list
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and points rate [<points_rate>]
    Then in property [<property>] room [<room>] rate [<points_rate>] reservation confirm page
    When apply FNA on reservation confirm page
    Then FNA is applied on reservation confirm page
    When reservation confirm
    Then in property [<property>] room [<room>] reservation review page
    When reservation review done
    Then current reservation in trips page

    Examples:
      | location | property              | room           | points_rate |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 奖励住宿       |
