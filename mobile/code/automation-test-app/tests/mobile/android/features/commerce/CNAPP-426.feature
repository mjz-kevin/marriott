Feature: [Android] |Add Hotel Detail, Call and Address Icons on Header| Validate call icons can go to dialing page
"""
  When: Users open the app and click on trips tab
  And: Users will be located at trips page

  When: Users click on reservation
  And: Users will stay at the trips detail page

  Then: There are there icons displayed under the hotel name in order:
  hotel icon
  call icon
  direction icon
  (see attachment)

  When: Users click on call icon
  And: Users should be jumped to dialing page
"""

  @SilverUser
  Scenario: Main process
    Given have a trip
    Given in trips page
    When select first reservation in trips page
    Then  in reservation view page
    When click call icon on reservation view page
    Then  in dialing page

    
