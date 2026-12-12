Feature: Perform a search using City in location field
"""
*Scenario:* The user should be able to perform a search by entering city in the location field.

*Given * User is on Book a stay screen
*When*  User enters a city for.eg. Miami, FL
*Then*   Search Results are displayed with the properties in the city of 'Miami'
"""

  Scenario: Main Process
    Given in home page
    When find hotel by destination=Miami, FL
    Then the property list page is displayed
    Then the first property name contain [Miami]

