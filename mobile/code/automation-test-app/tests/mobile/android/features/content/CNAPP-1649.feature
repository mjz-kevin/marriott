Feature:[Android] Bonvoy APP Icon Shortcut - Book - Set Default Landing as Homepage
"""
Test Case 1: Guest User
Given: Guest User
When: User long press on CN Bonvoy APP icon on device
And: User taps ‘Book 预订’
Then: User will be taken to in-app Home screen be default (previously, user will be to Search Options page)

Test Case 2: Logged-In User
Given: Logged-In User
When: User long press on CN Bonvoy APP icon on device
And: User taps ‘Book 预订’
Then: User will be taken to in-app Home screen be default (previously, user will be to Search Options page)
"""


  @GuestUser
  Scenario: Guest
    Given in home page
    When click marriott shortcut book
    Then in home page

  @MemberUser
  Scenario: Member User
    Given in home page
    When click marriott shortcut book
    Then in home page
