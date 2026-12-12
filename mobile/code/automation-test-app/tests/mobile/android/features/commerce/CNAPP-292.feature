Feature: E2E Testing: Booking using FNA
"""
Given: User launches the Marriott app and is on the home page
And: User signs in as a Marriott Bonvoy member
And: User goes to Book tab, enters a location and selects desired location from the auto-suggestions
And: User select stay dates from the Calendar Page
And: User selects Marriott Bonvoy Points Rate on the Special Rates section on Search Options
And: User clicks on “Find Hotel” button
And: Search Results are displayed in Points rate
When: User clicks on “View Rate” button for either of the properties
Then: User is navigated to RLM Page à Points tab. User can see options for  Points rates
When: User chooses a Points/Redemption Rate
Then: User is navigated to Review Reservation Page. User can see the eligible FNAs which are redeemable
When: User selects one or more FNAs
And: Returns to the Review Reservation Page
Then: The total points should be deducted by the points provided by FNA(s). This is shown in the Summary of Charges
When: User clicks on Book Now button
Then: The booking is completed successfully, and the Reservation Confirmation Page is displayed with the correct Points break up in the Summary of Charges.
"""

  @FnaUser
  Scenario Outline: Main Process
    Given in home page
    When switch destination[<property>] on home page
    And use point on home page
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
    Given have reward on reservation review page
    When use one FNA on reservation review page
    Then check use one FNA on reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in reservation confirm page
    And check cost total on reservation confirm page
    Examples:
      | property    | room       | rate       |
      | 上海大宁福朋喜来登酒店 | 客房, 1 张特大床 | 兑换 |
