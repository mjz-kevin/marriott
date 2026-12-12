# -*- coding: utf-8 -*-
Feature: iOS Debug
  Smoke check home page on a real iPhone

  @debug
  Scenario: Check Home Page
    Given first time launch app and login as guest
    Then the find hotel button is displayed
