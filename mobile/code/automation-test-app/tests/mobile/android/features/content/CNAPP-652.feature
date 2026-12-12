Feature:[Android]|HomePage | Validate China Change Password Via Email
"""
Given: Launch the App, and nav to page by Sign In → Need Help Signing In? → Forgot Password?
When: On Reset Password Page(重置密码) type your email and name click Submit then navigate to Change Password Page (更改密码) then click Reset password by email text(通过电子邮件发送重置密码链接) which is under SMS verify code
Then: ChinaChangePasswordViaEmailFragment should appear as attachment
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
    When input account[15316064142] firstname[James] lastname[Zhang] country[中国] on forget-password page
    Then in reset-password page
    When click resend by email on reset-password page
    Then check resnd by email displayed on reset-password page
