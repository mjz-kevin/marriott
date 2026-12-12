# -*- coding: utf-8 -*-
Feature: First property card on map view
  Jira: CNAPP-476
  iOS parity with GTI-2435; Silver Elite 431131608 / Marriott123

  @SilverUser @regression
  Scenario Outline: Map view shows first property card by default
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    When switch property list to map view
    Then the first property card is shown on map view

    Examples:
      | location |
      | 上海       |
