# -*- coding: utf-8 -*-
Feature: Make Reservation
  Jira: CNAPP-298
  Member user single-room booking through to trips (iOS parity with Android CNAPP-001 core flow)

  @MemberUser @regression
  Scenario Outline: Make reservation by member user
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

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
