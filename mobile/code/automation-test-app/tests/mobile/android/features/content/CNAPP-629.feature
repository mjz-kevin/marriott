Feature:[Android]|HomePage | Validate Wishlist Prompt
"""
Given: Launch app while not signed in
When: Search any location
And: Click on the Heart Icon on any property
Then: Wishlist prompt should display as attachment
"""


  @GuestUser
  Scenario: Main Process
    Given in home page
    When find hotel by location=上海
    Then the property list page is displayed
    When click first property on property list page
    Then in property detail page
    When click favorite button on property detail page
    Then wishlist is displayed by guest on property detail page
