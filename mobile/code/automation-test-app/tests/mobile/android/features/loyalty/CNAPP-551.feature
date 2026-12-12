Feature:[Android]|Loyalty - Share Sheet| Validate UI identical to legacy Android UI
"""
Given: Users log in with valid credentials and will be direct to the homepage
When: Users click on the 'Accounts'
And: Users click on the person icon on the top left
And: Users click on the lifetime progress bar near the middle of the screen
And: Users click on the share icon on the top right
Then: The Share Your Achievements page should be displayed as attachment, and the UI should be identical to legacy Android UI
"""

  @ProfileUser
  Scenario: Main Process
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    When go to lifetime-progress page on account-profile page
    Then in lifetime-progress page
    When go to lifetime-share page on lifetime-profile page
    Then visual check content view on lifetime-share page
