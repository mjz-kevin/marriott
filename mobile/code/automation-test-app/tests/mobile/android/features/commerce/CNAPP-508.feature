Feature: Search for properties by applying multiple special rates like Marriott Bonvoy Points, Senior, Government and Corp Rates
"""
*Precondition*:
User should login with valid member id and password

User has selected Location and Stay Dates
User should be on Search options screen

*Given* User is on Special Rates/Points screen
*When* User selects multiple special rates like Marriott Bonvoy Points, AAA/CAA, IBM, Senior Discount and MMF (Marriott Family and Friends)
*And* User applies the above rates to the search criteria
*And* User searches for properties by tapping on “Find Hotels” button

*Then* Search results should be displayed with the properties offering all or some of the applied special rates.
"""

  @MemberUser
  Scenario: Main Process
    Given in home page
    When switch location[上海] on home page
    And add special codes [IBM,AAA,MMF] on home page
    And click find hotel
    Then the property list page is displayed
    And has special code on property list page
