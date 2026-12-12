Feature:[Android]|HomePage | Validate Create WishList
"""
Given: Launch the app and signin
When: Go account -> Wishlist page
And: You should see '+' icon appear in the top right
Then: Go through create wishlist process and the ui should same as legacy ui
"""


  @MemberUser
  Scenario: Main Process
    Given in home page
    When go to account page
    Then in account page
    When find wish list on account page
    And go to wish list page on account page
    Then in wish list page
    When create wish on wish list page
    Then check currently wish in wish list page
