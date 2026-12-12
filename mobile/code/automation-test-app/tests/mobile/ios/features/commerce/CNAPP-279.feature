# -*- coding: utf-8 -*-
Feature: Point Savers Booking with P17
  Jira: CNAPP-279
  Aligned with APP-6725: point savers (P17) special rate booking

  @MemberUser @regression
  Scenario Outline: Complete point savers booking with P17 special rate
    Given in home page
    When select special rates <special_rate> on home page
    And find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] in property list
    When click property name [<property>] in property list
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and point savers rate [<rate>]
    Then in property [<property>] room [<room>] rate [<rate>] reservation confirm page
    When reservation confirm
    Then in property [<property>] room [<room>] reservation review page
    When reservation review done
    Then current reservation in trips page

    Examples:
      | location | property              | room           | special_rate | rate           |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | P17          | 积分优惠房价     |
