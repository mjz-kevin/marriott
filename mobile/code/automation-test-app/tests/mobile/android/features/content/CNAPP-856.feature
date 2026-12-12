Feature:[Android]|HomePage | Validate Need Help Dialog
"""
Given: Launch App
When: Nav to sign in page
And: Click on Need Help
Then: UI should appear the same as legacy ui as attachment
"""

  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to join marriott view on home page
    Then in join marriott page
    When go to login page on join marriott page
    Then in login page
    When go to need-to-help page on login page
    Then in login-need-to-help page
