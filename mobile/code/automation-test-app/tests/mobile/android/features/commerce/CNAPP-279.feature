Feature: E2E Testing: Point Savers Booking with P17(pointSavers) Rate Code
"""
Given: User has entered a location and selected a location from the auto-suggestions
And: User selects stay dates from the calendar
When: User selects the P17 (Point Savers) rate code from the Special rates section on Search Options page
And: In the Search results page, user chooses a property which offers Point Savers by clicking on "View Rates" button
And: In the RLM Page--> Special tab, user selects a Points Saver rate (Point Savers Rate is shown as Points Rate with the original Points struck out)
And: User selects the point saver rate.
Then: The Summary of Charges displays the correct Points charges in the Review Reservation Page.
When: User clicks on "Book Now" button in Review Reservation Page.
Then: The booking is completed successfully and the Reservation Confirmation Page is displayed.
And: Points charged should be correctly displayed in the Summary of Charges of Reservation Confirmation Page.
"""

  @PointUser
  Scenario Outline: Main Process
    Given in home page
    When switch destination[<property>] on home page
    And add special codes [P17] on home page
    And select date [2026-11-1] on home page
    And click find hotel
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] on property list page
    When click property name [<property>] on property list page
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page on property detail page
    Then in [<property>] rate list page
    Given in rate list page
    When select special code [<special_code>] rate [<rate>]
    Then rate=[<rate>] on reservation review page
    And check cost total by point on reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in reservation confirm page
    And check cost total on reservation confirm page
    Examples:
      | property  | special_code | rate             |
      | 上海嘉定喜来登酒店 | PointSavers  | PointSavers 兑换 |
