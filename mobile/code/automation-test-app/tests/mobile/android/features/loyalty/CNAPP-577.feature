Feature:[Android]|Loyalty - Ambassador - Experiences| Validate UI identical to legacy Android UI
"""
Given: Ambassador Elite Users log in with valid credentials and will be direct to the homepage
When: Users click on the 'Accounts'
And: Users click on the 'Preferences'
And: Users click on the 'Ambassador Preferences'
And: Users enter to Ambassador Elite Preferences page and click on the 'Experiences'
Then: the Experiences page should be displayed as attachment, and the UI should be identical to legacy Android UI
"""

  @AmbassadorUser
  Scenario: Main Process
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    When go to preference page on account-profile page
    Then in account-preference page
    When go to ambassador-preference page on account-preference page
    Then in ambassador-preference page
    When go to ambassador-experiences page on ambassador-preference page
    Then in ambassador-experiences page
    And visual check on ambassador-experiences page
