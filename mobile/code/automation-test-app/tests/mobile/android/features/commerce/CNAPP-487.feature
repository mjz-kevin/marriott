Feature: Verify user is able to save properties to Wishlist on the Hotel Details Page
"""
*Given* User is signed into the app
*And* User searches for properties by entering location and dates
*And* User taps on any property image from search results page
*And* User lands on the Hotel Details Page
*When* Member taps on the heart icon on top right corner of Hotel Details page
*Then* Wishlist Modal will open
*When* User taps on Create Wishlist option
*And* Enters a name for the Wishlist
*And* taps on Save option
*Then* The property should be saved to the user's newly created wishlist
*When* User goes to Wishlist tab on the navigation menu.
*Then* The property should be displayed in the created wishlist.
"""

  @MemberUser
  Scenario: Main Process
    Given in home page
    When find hotel by location=上海
    Then the property list page is displayed
    When click first property on property list page
    Then in property detail page
    When click favorite button on property detail page
    Then wishlist is displayed on property detail page
    When save wishlist on property detail page
    When go to account page
    Then in account page
    When find wish list on account page
    Then check currently saved property in wish list on account page
