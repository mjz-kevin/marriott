# -*- coding: utf-8 -*-
Feature: Flexible Dates Booking for ERS properties
  Jira: CNAPP-271
  Guest/member flexible-date search reaches property detail (ADF) for ERS inventory

  @MemberUser @regression
  Scenario Outline: Flexible dates search opens ERS property detail
    Given in home page
    When enable flexible dates search on home page
    And find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] in property list
    When click property name [<property>] in property list
    Then in property [<property>] detail page

    Examples:
      | location | property              |
      | 上海       | 上海雅居乐万豪侯爵酒店 |
