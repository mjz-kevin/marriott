Feature:[Android]|HomePage | Validate Member Number Tooltip Dialog
"""
Given: Launch the app, Nav to the page by Sign In → Need to Activate Your Account?
When: On Activate My Account Page click tips icon which is end of Member Number Input.
Then: MemberNumberTooltipDialog should appear as attachment
"""

  Background:
    Given display privacy policy on landing page
    When agree privacy policy on landing page
    Then in welcome page

  @resetAPP @onlyLaunchApp
  Scenario: Main Process
    When go to login page on welcome page
    Then in login page
    When go to activate-account page on login page
    Then in activate-account page
    When click member icon on activate-account page
    Then check forget member number sheet displayed on activate-account page