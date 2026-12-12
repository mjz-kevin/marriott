Feature: E2E Testing: Cancel Some Rooms (Cash booking)
"""
*E2E Testing: Cancel Some Rooms (Cash booking)*

*Pre-Condition:* User should book a Cash reservation with multi rooms. (Make a reservation and check the cancellation policy on rev res page regarding the cancellation charge).

*Given* User signs into the Marriott Bonvoy App
*When* User taps on the Trips tab
*Then* Trips screen is displayed with three tabs on top of screen - Current, Past and Cancelled
*And* User is to be able to view the Upcoming trip/reservation under the Current tab
*When* User taps on the booking and navigates to Stay Details Page.
*When* User taps on "Cancel Some Rooms"
*Then* User should be navigated/redirected to Marriott website
*And* User logs in with same credential on the website
*And* User navigates to "My Trips" and finds the reservation
*When* User cancels some number of rooms.
*Then* the updated reservation details should be populated to mobile app in current trips.
"""

  @MemberUser
  Scenario: Main Process
    Given make a reservation that has [2] rooms
    Given in trips page
    When find reservation in trips page
    When select current reservation in trips page
    Then in reservation view page
    When cancel some room on reservation view page
    # todo
