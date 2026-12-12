Feature:[Android] |Home page, non-dark mode | Verify member info banner and search bar on home page has been resized and repositioned
"""
Pre-condition - test accounts for various member tiers is set up and available for sign in and device's display setting for dark mode is not enabled.
GIVEN user is signed in to android bonvoy app
AND user lands on the homepage
THEN the member info banner is displayed underneath the home hero banner
AND the banner is displays member name, nights and points balance with corresponding member tier color as banner background color
AND the member loyalty status on the member info banner, with the information of user name, room nights, points balance
AND the search bar is available in the middle of the page underneath and overlapping the member info banner (See Figma design for Homepage_first release)
WHEN user scrolls up the page
AND home content reach the top of the screen
THEN the search bar not sticks to the top
"""
  
  @MemberUser
  Scenario: Member User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

  @SilverUser
  Scenario: Silver User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

  @GoldUser
  Scenario: Gold User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

  @PlatinumUser
  Scenario: Platinum User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

  @TitaniumUser
  Scenario: Titanium User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

  @AmbassadorUser
  Scenario: Ambassador User
    Given in home page
    Then check member banner content on home page
    Then visual check member banner on home page

