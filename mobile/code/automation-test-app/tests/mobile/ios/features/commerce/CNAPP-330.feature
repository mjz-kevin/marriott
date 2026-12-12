# -*- coding: utf-8 -*-
Feature: CN consent on reservation confirm
  Jira: CNAPP-330
  Member who did not accept CN enrollment consent sees consent on reservation confirm.
  Requires MEMBER account without prior CN consent acceptance (see team test data).

  @MemberUser @regression
  Scenario Outline: CN consent on reservation confirm page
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
    Then cn consent is displayed on reservation confirm page

    Examples:
      | location | property              | room           | rate              |
      | 上海       | 上海雅居乐万豪侯爵酒店 | 豪华双床房, 客房, 2张双人床 | 会员房价 灵活退改， |
