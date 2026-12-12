Feature: [Android]|Shop - China City Pick List Dialog| Validate UI identical to legacy Android UI
"""
Given: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123

When: Users book a reservation
And: Users click on Location Search
And: Users click on 2nd chip (translates to Destinations)
Then: The China City Pick List Dialog should be displayed, and the UI should be identical to legacy Android UI
"""

  Scenario: Main Process
    Given in home page
    When go to location page on home page
    Then in location page
    When swipe to city pick list view on location page
    Then check city pick list on location page

