Feature:[Android]|HomePage | Validate Country or State List
"""
Given: Launch App without signin
When: Nav to Country/Region page by Join Now -> select Country/Region
Then: UI should appear the same as legacy ui as attachment
"""


  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to join marriott view on home page
    Then in join marriott page
    When go to country region page on join marriott page
    Then in country region page
    And visual check country region page
