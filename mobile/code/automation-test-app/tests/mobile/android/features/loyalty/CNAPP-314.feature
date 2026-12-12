Feature:[Android]| Loyalty | Validate Benefits
"""
Given: Launch app and signin with different tier account.
When: Nav to page by: Click on Account and click the benefits banner in the top
Then: Validate the page ui should be same as legacy ui.
"""

  @MemberUser
  Scenario: Member User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

  @SilverUser
  Scenario: Silver User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

  @GoldUser
  Scenario: Gold User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

  @PlatinumUser
  Scenario: Platinum User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

  @TitaniumUser
  Scenario: Titanium User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

  @AmbassadorUser
  Scenario: Ambassador User
    Given in account page
    When go to benefit page on account page
    Then in account-benefit page
    And visual check header image on account-benefit page
    And visual check items image on account-benefit page

