Feature:[Android/iOS] Discover Tab MVP - Bottom Tab an Tab Icon
"""
Test Case 1: Non selected Icon
Given: User Open App
Then: check discovery tab Icon show non selected Icon and it's clickable

Test Case 2: Selected Icon
Given: User Open App
When: Click discovery tab Icon
Then: check discovery tab Icon show selected Icon and it's non-clickable

Test Case 3:Back to top Icon
Given: User Open App
When: Click discovery tab Icon
Then: Show discovery page
When:User slide down discovery page
Then: check discovery tab Icon show back to top Icon and it's clickable
When: User click back to top Icon
Then: Discovery page back to top
"""


  @GuestUser
  Scenario: Non selected Icon
    Given in home page
    Then visual check discover nav image [unselected]

  @GuestUser
  Scenario: Selected Icon
    Given in home page
    When go to discover page
    Then in discover page
    And visual check discover nav image [selected]

  @GuestUser
  Scenario: Back to top Icon
    Given in home page
    When go to discover page
    Then in discover page
    When scroll up
    Then visual check discover nav image [to-top]

