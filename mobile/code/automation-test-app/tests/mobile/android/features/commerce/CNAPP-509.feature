Feature: Validate Reservation modify flow for Points Booking
"""
This TC should be deleted

Precondition:
User should login to the Marriott Bonvoy App with valid member id and password
User should have made a Points Booking

*Given* User is on Stay Details Page of the Points Reservation
*When* User taps on the Overflow Menu (3 dots on the top right corner)
*Then* Modify Reservation option should not be displayed

*Given* User is on Reservation Details Page of the Points Reservation
*When* User scrolls down to the bottom of Reservation Details Page
*Then* Modify Reservation option should not be displayed.

*Given* User is Reservation Details Page of the Points Reservation
*When* User goes to Stay Information section
*Then* User should not see option to modify the Stay Dates, # of Rooms & Guests and Room Type
"""

  @PointUser
  Scenario: Main Process
    Given have a point trip
    Given in trips page
    When find reservation in trips page
    When select current reservation in trips page
    Then in reservation view page
    Then no modify action on reservation view page
    When go to detail on reservation view page
    Then no modify action on reservation view detail page
