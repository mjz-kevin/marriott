Feature: E2E Testing: Flexible Dates Booking for ERS properties
"""
  Given: User has entered a location and selected a location from the auto-suggestions
And: User selects stay dates from the calendar
And: User selects the "My dates are flexible" checkbox
And: User taps on "Find Hotels" button in the Search Options page.
And: Search results are displayed to the user
When Choose the property
Then "Browse Dates" button displayed for property
When: User taps on the "Browse Dates" button for a ERS property
And: User is taken to the Flexible Dates Calendar page with rates displayed for each day of the month (Verify that nightly rates are shown for each night)
And: User selects any dates from the Flexible Dates Calendar (Verify that Nightly Average Rate is displayed for the stay)
Then: User is navigated to RLM Page with all the room-rate types displayed for the ERS property
When: User selects a room-rate type
Then: User is navigated to the Review Reservation displayed with the summary of all the selections made and Book Now button.
When: User clicks on "Book Now" button
Then: The booking is completed successfully and the Reservation Confirmation Page is displayed.
"""

  @MemberUser
  Scenario: Main Process
    Given in home page
    When switch location[上海] on home page
    And select flexible date on home page
    And click find hotel
    Then the property list page is displayed
    When click first property on property list page
    Then in property detail page
    When go to rate list page on property detail page
    Then flexible date is display on property detail page
    When select checkin&checkout date in flexible date on property detail page
    Then in rate list page
    When select first room and first rate
    Then in reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in reservation confirm page
