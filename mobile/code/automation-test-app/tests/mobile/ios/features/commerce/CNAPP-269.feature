# -*- coding: utf-8 -*-
Feature: Cancel Some Rooms Cash Booking
  Jira: CNAPP-269
  Aligned with APP-530: multi-room cash booking then cancel some rooms via web

  @MemberUser @regression
  Scenario Outline: Open cancel some rooms web flow for multi-room cash booking
    Given in home page
    When set number of rooms to <room_count>
    And find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] in property list
    When click property name [<property>] in property list
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and rate [<rate>] for <room_count> rooms
    Then in property [<property>] room [<room>] rate [<rate>] reservation confirm page
    Given in reservation confirm page
    When reservation confirm
    Then in property [<property>] room [<room>] reservation review page
    Given in reservation review page
    When reservation review done
    Then current reservation in trips page
    Given in trips page
    When select current reservation in trips page
    Then in property [<property>] reservation view page
    When cancel some rooms on reservation view page
    Then cancel some rooms web view is displayed

    Examples:
      | room_count | location | property              | room           | rate              |
      | 3          | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
