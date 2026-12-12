Feature:[Android]|HomePage | Validate Enable Notification Nudge
"""
Given: Launch app and log in
When: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123
Then: The notification nudge prompt should appear on home screen after successfully signing in
And: UI should appear the same as legacy ui (as attachment)
"""

  @resetAPP @onlyLaunchApp
  Scenario: Agree Marriott Policy
    Given display privacy policy on landing page
    When disagree privacy policy on landing page
    Then check in disagree privacy policy double confirm on landing page
    When agree privacy policy in double confirm on landing page
    Then in welcome page


  @resetAPP @onlyLaunchApp
  Scenario: Browser Mode
    Given display privacy policy on landing page
    When disagree privacy policy on landing page
    Then check in disagree privacy policy double confirm on landing page
    When go to browser mode on landing page
    Then in browser mode page
    When click [search bar] on browser mode page
    Then in privacy policy on landing page
    Given disagree privacy policy on landing page
    And go to browser mode on landing page
    When click [login] on browser mode page
    Then in privacy policy on landing page
    Given disagree privacy policy on landing page
    And go to browser mode on landing page
    When click [join] on browser mode page
    Then in privacy policy on landing page
    Given disagree privacy policy on landing page
    And go to browser mode on landing page
    When click [member benefits] on browser mode page
    Then in privacy policy on landing page
    Given disagree privacy policy on landing page
    And go to browser mode on landing page
    When click [brand info] on browser mode page
    Then in privacy policy on landing page
    Given disagree privacy policy on landing page
    And go to browser mode on landing page
    When click [agree CTA] on browser mode page
    Then in privacy policy on landing page
