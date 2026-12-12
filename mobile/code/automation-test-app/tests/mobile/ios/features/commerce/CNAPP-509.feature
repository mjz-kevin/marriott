# -*- coding: utf-8 -*-
Feature: Points Booking Modify Flow
  Jira: CNAPP-509
  Aligned with APP-52067: modify reservation not available for points booking

  @MemberUser @regression
  Scenario Outline: Modify reservation is not shown for points booking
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
    When select room [<room>] and points rate [<points_rate>]
    Then in property [<property>] room [<room>] rate [<points_rate>] reservation confirm page
    When reservation confirm
    Then in property [<property>] room [<room>] reservation review page
    When reservation review done
    Then current reservation in trips page
    When select current reservation in trips page
    Then in property [<property>] reservation view page
    Then modify reservation option is not displayed

    Examples:
      | location | property              | room           | points_rate |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 奖励住宿       |
