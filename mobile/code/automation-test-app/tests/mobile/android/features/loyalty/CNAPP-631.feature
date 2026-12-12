Feature:[Android]| Loyalty | Validate Profile
"""
Given: Launch app and sign in.
When: Nav to Profile page by click on Account
Then: Validate the page ui should be same as legacy ui.
"""

  @ProfileUser
  Scenario: Main Process
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    And visual check content view on account-profile page

