# -*- coding: utf-8 -*-
Feature: City Search in Location Field
  Jira: CNAPP-461
  Aligned with APP-10428: search by entering city in the location field

  @regression
  Scenario Outline: Perform search using city in location field
    Given in home page
    When find hotel by searching city <city> in location field
    Then the property list page is displayed

    Examples:
      | city |
      | 上海   |
      | 三亚   |
