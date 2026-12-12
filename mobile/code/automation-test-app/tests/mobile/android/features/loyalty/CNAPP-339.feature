Feature:Extended CN context should be display correctly to the marketing consents for China customers
"""
Scenarios: Extended CN context should be display correctly to the marketing consents for China customers
Given: Users open the app and locate to Join in page
Then: 1. Scroll down and able to see the correct context with checkbox as follow:
我同意接收万豪集团提供的账户更新、计划资讯和优惠信息。
我同意万豪集团出于营销目的向受权许可方（详见《中国大陆隐私声明》）提供我的个人信息。
2.The checkbox should be unselected status.
"""

  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to join marriott view on home page
    Then in join marriott page
    When scroll up to bottom
    Then check marriott policy recommended option displayed on join marriott page