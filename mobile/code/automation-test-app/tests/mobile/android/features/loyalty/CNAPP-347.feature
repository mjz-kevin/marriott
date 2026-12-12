Feature:Collected personal data list should be added in Android App
"""
Scenario: User should be able to find an entry point to a list of personal information be collected by Android App.
Given: User is launches the app
And: Tab the Account tab on the bottom, and click the settings icon on the upper right
When: Scroll down the page
When: User click on "个人信息收集清单"
Then: Direct to a brand new web page that user can see all collected personal information. The content should be incosistance as expected.
When: Click on back arrow
Then: User can go back to the previous setting page.
"""

  @MemberUser
  Scenario: Main Process
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    When go to collected-personal-info page on account-profile page
    Then in collected-personal-info page