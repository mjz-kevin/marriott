Feature:[Android]|HomePage | Validate Enable Notification Nudge
"""
Given: Launch app and log in
When: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123
Then: The notification nudge prompt should appear on home screen after successfully signing in
And: UI should appear the same as legacy ui (as attachment)
"""
  Background:

  @MemberUser @resetAPP
  Scenario: Main Process
    Then check notification nudge on home page
