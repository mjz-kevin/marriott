Feature: E2E Testing: Mixed Cash + Points Booking
"""

Given: User launches the Marriott app and is on the home page
And: User signs in as a Marriott Bonvoy member
And: User goes to Book tab, enters a location and selects desired location from the auto-suggestions
And: User select stay dates from the Calendar Page
And: User selects Marriott Bonvoy Points Rate on the Special Rates section on Search Options
And: User clicks on “Find Hotel” button
And: Search Results are displayed in Points rate
When: User clicks on “View Rate” button for either of the properties
Then: User is navigated to RLM Page à Points tab. User can see options for Cash + Points rates (Ex: 100USD + 20,000 Points)
When: User chooses a Cash + Points Rate
Then: User is navigated to Review Reservation Page. User can see the Cash + Points break up in the Summary of Charges correctly
When: User clicks on Book Now button
Then: The booking is completed successfully, and the Reservation Confirmation Page is displayed with the correct Cash + Points break up in the Summary of Charges."""

  @PointUser
  Scenario Outline: Main Process
    Given in home page
    When switch destination[<property>] on home page
    And use point on home page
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
    When select room [<room>] and rate [<rate>]
    Then in property [<property>] room [<room>] rate [<rate>] reservation review page
    And check cost total by cash&point on reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in reservation confirm page
    And check cost total on reservation confirm page
    Examples:
      | property    | room       | rate      |
      | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | “现金+积分”兑换 |
