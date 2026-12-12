# -*- coding: utf-8 -*-
Feature: Brand Unavailability Message
  Jira: CNAPP-466
  Aligned with APP-8474: selected brand not available at searched location

  @regression
  Scenario Outline: Verify brand unavailability message on search results
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    When apply brand filter <brand> on property list
    Then the brand unavailability message is displayed

    Examples:
      | location | brand  |
      | 丽江       | 宝格丽 |
