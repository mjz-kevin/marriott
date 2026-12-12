Feature: Verify Guaranteed and Non Guaranteed Preferences for Single Room on the Review Reservation screen.
"""
*TEST DATA :   Courtyard Gaithersburg Washingtonian Center*

*Verify Guaranteed and Non Guaranteed Preferences for Single Room*

*{+}Steps to Reproduce{+}*

*Given* User search Property for single room reservation for the property : *Courtyard Gaithersburg Washingtonian Center"*
*When* User *Clicks* on "*Check Availabilty*" button after selecting the room type*(Single)*, number of guests ,currency ,Special rates ,Marriott Bonvoy points(if applicable) and date.
*AND* User is presented with the Rate list menu page with available rooms along with charges.
*Then* User selects the rooms and clicks on Select button.
*AND* User is presented with the "*Review Reservation screen"*.
*Then* User scrolls down to the "*Preferences & Accesibility*" section and clicks on the Side arrow
*AND *User chooses the Room preferencs and clicks on *SAVE* button.
*THEN* User is taken back to the *Review reservation Screen.*
*AND* Clicks on the *BOOK NOW* button.
*Then* User successfully completes the reservation
*And* User displayed with Guaranteed and Non Guaranteed Preferences in Reservation Details under Preferences & Accessibility .
"""

  @MemberUser
  Scenario: Main Process
    Given remove all credit cards
    Given in home page
    When find hotel by location=上海
    Then the property list page is displayed
    When click first property on property list page
    Then in property detail page
    When go to rate list page on property detail page
    Then in rate list page
    When select first room and first rate
    Then in reservation review page
    When go to preference page on reservation review page
    Then in reservation review preference page
    When request feather free room on reservation review preference page
    Then in reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in reservation confirm page
    Then check preference on reservation confirm page
