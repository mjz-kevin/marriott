Feature:[Android]|HomePage | Validate Enable Notification
"""
Given: Launch fresh install of app

When: Click Join and create new account

Then: After successfully joining, the prompt should appear on the home screen.
"""

  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to join marriott view on home page
    Then in join marriott page
    When register a HK account on join marriott page
    Then check notification fullscreen on home page
