# -*- coding: utf-8 -*-
Feature: Reservation view call icon
  Jira: CNAPP-426
  iOS parity with CNAPP-403; member with active reservation

  @MemberUser @regression
  Scenario Outline: Call hotel from reservation view header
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
    When reservation confirm
    Then in property [<property>] room [<room>] reservation review page
    Given in reservation review page
    When reservation review done
    Then current reservation in trips page
    When select current reservation in trips page
    Then in property [<property>] reservation view page
    When tap call hotel on reservation view page
    Then phone dialer is displayed

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
