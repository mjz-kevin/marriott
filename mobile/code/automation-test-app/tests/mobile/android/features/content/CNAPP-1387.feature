Feature:[Android] |Launch Ads| Validate user can see different template when user open the app
"""
Given: Users open the app

When: Bonvoy app is opening
And: Launch ads template 1 will display
(Template 1 format as follows)
When: Clicking on skip button
And: Home page will display to the user (Skip the countdown)

When: Bonvoy app is opening
And: Launch ads template 2 will display
(Template 2 format as follows)
When: Clicking on Book now button
And: Deeplink for book button will display to the user (Skip the countdown)

When: Bonvoy app is opening
And: Launch ads template 3 will display
(Template 3 format as follows)
When: Clicking on skip button
And: Home page will display to the user (Skip the countdown)
"""

  Background:
    Given ensure has ads


  @MemberUser
  Scenario: Skip
    When re-open marriott app
    When click skip button in ads page
    Then in home page

  @MemberUser
  Scenario: Book Now
    When re-open marriott app
    When click book now button in ads page
    Then not in home page
