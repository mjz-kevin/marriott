Feature:[Android]|HomePage | Validate Activate Member Number Dialog
"""
Given: Launch the app without sign in
When: Nav to Activate My Account page
Then: UI should appear the same as legacy ui as attachment
"""


  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to join marriott view on home page
    When go to login page on join marriott page
    Then in login page
    When go to activate-account page on login page
    Then in activate-account page
