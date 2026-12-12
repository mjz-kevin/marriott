Feature:[Android]| Loyalty | Validate Lifetime status
"""
Given: Launch app and sign in.
When: Nav to Profile page by click on Account
And: Click on Nights this year and then click on See lifetime status progress
Then: Validate the page ui should be same as legacy ui.
"""

  @ProfileUser
  Scenario: Main Process
    Given in home page
    When go to account page
    Then in account page
    When go to profile page on account page
    Then in account-profile page
    When go to lifetime-progress page on account-profile page
    Then in lifetime-progress page
    And visual check content view on lifetime-progress page
