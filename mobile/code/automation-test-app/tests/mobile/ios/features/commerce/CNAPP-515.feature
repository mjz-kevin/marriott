# -*- coding: utf-8 -*-
Feature: Hotel Rate Details on Review Reservation
  Jira: CNAPP-515
  Aligned with APP-11980: rate details on review reservation screen

  @MemberUser @regression
  Scenario Outline: Validate hotel rate details on review reservation screen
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
    When open rate details on reservation confirm page
    Then the rate details screen is displayed

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
