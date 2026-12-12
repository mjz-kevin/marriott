Feature:[Android/iOS] | Launch Ads | Open deeplink/weblink from launch ads
"""
GIVEN the user is a login member
GIVEN the Launch Ads is configured a CTA to deeplink/weblink
WHEN the user launch APP
THEN display the configured launch Ad
AND user click the CTA
THEN app should redirects user to the configured deeplink/weblink
"""


  @MemberUser
  Scenario: Main Process
    Given ensure has ads
    When re-open marriott app
    And click book now button in ads page
    Then not in home page
    And in offer page
