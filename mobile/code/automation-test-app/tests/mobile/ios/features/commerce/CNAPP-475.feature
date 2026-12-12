# -*- coding: utf-8 -*-
Feature: Shop Hotel Transit UI
  Jira: CNAPP-475
  Silver Elite member validates Shop Hotel Transit UI on iOS

  @SilverUser @regression
  Scenario: Validate Shop Hotel Transit UI for Silver Elite member
    Given in home page
    Then the shop hotel transit UI is displayed
    Then the silver elite tier is displayed
    When find hotel by location=上海
    Then the property list page is displayed
