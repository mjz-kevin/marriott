# -*- coding: utf-8 -*-
Feature: Points rate display on search results
  Jira: CNAPP-357
  iOS parity with GTI-2339 / GTI-2494; Silver Elite test account

  @SilverUser @regression
  Scenario Outline: Points rate on property card when rooms redeemable
    Given in home page
    When select special rates 使用积分 on home page
    And select specific search dates starting in <offset> days for 1 night(s)
    And find hotel by location=<location>
    Then the property list page is displayed
    Then the first property card shows points rate

    Examples:
      | location | offset |
      | 上海       | 45     |

  @SilverUser @regression
  Scenario Outline: No points availability messaging on property card
    Given in home page
    When select special rates 使用积分 on home page
    And select specific search dates starting in <offset> days for 1 night(s)
    And find hotel by location=<location>
    Then the property list page is displayed
    Then the first property card shows no points availability

    Examples:
      | location | offset |
      | 丽江       | 7      |
