# -*- coding: utf-8 -*-
Feature: Optional address fields for signed-in users
  Jira: CNAPP-381
  Aligned with CNAPP-146 / APP-58824

  @MemberUser @regression
  Scenario Outline: Address line and city marked optional on confirm for member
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
    Then address line and city are marked optional on reservation confirm page

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
