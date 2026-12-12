# -*- coding: utf-8 -*-
Feature: China city pick list dialog
  Jira: CNAPP-421
  iOS parity with Android shop China city pick list UI; Silver Elite 431131608 / Marriott123

  @SilverUser @regression
  Scenario: Validate China city pick list dialog on location picker
    Given in home page
    When open location picker on home page
    Then china city pick list dialog is displayed
