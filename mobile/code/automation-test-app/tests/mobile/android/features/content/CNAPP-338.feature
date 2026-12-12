Feature:[Android]|HomePage | Validate Sign in Dialog
"""
Given: Launch the app with sign in
When: Click Sign In on Home Screen
Then: UI should appear the same as legacy ui as attachment (IOS is different with Android, please see comment)
"""

  @GuestUser
  Scenario: Guest user
    Given in home page
    When go to join marriott view on home page
    Then in join marriott page
