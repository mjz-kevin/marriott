Feature:[Android] |Home page| Verify Home Hero placement size/shape
"""
GIVEN user is signed in to android bonvoy app
AND user lands on the homepage
THEN the home hero placement is in square size
AND the home hero's target key for dev build is Android_HomeDiscoverHero_Dev (this can be verified using Proxyman or Charles proxy)
"""

  @MemberUser
  Scenario: Main Process
    Given in home page
    Then visual check home hero on home page