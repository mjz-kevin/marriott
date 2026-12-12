# -*- coding: utf-8 -*-
Feature: Check Property List
  Jira: CNAPP-807
  Organic search validates property list results (iOS parity with Android CNAPP-002)

  @regression
  Scenario Outline: Verify property list for location search
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Then the first property name is <first_property>

    Examples:
      | location | first_property        |
      | 上海       | 上海雅居乐万豪侯爵酒店 |
      | 三亚       | 三亚福朋喜来登酒店     |
