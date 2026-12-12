Feature:[Android/iOS] | Launch Ads | Verify the Skip AD
"""
GIVEN the user is a login member
GIVEN the Launch Ads is configured
WHEN the user launch APP
THEN display the configured launch Ad, and there is a 3s count down button in top right
AND user click the skip
THEN user should be redirected to the app directly without waiting
"""


  @MemberUser
  Scenario: Main Process
    Given ensure has ads
    When re-open marriott app
    And click skip button in ads page
    Then not in ads page
    But in home page
