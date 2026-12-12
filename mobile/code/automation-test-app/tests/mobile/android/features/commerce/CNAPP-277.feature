Feature: E2E Testing-Cancel Points/Redemption booking
"""
User has made a Redemption/Points reservation for future dates

Given User signs into the Marriott Bonvoy App
And User navigates to Trips tab
And User taps on the Redemption Reservation
And User taps on Reservation Details
When User taps on “Cancel Reservation”
Then User is presented with "Cancel Your Reservation" confirmation pop up with two options: a.Dismiss the pop up b.Continue to cancel the booking
When User selects the continue button
Then The reservation should be cancelled successfully
And The points deducted should be added back to the user’s account on mobile app
"""

  @PointUser
  Scenario: Main Process
    Given have a point trip
    Given in trips page
    When find reservation in trips page
    When select current reservation in trips page
    Then in reservation view page
    When cancel reservation on reservation view page
    Then current canceled reservation in trips page
