Feature:[Android]|HomePage | Validate Reset Password Dialog
"""
Given: Launch the app
When: Nav to the page by Sign In-> Need Help Signing In? -> Fotgot Password?
Then: Reset Password Dialog should appear as legacy ui
"""

  Background:
    Given display privacy policy on landing page
    When agree privacy policy on landing page
    Then in welcome page

  @resetAPP @onlyLaunchApp
  Scenario: Main Process
    When go to login page on welcome page
    Then in login page
    When go to need-to-help page on login page
    Then in login-need-to-help page
    When go to forget-password page on login-need-to-help page
    Then in forget-password page