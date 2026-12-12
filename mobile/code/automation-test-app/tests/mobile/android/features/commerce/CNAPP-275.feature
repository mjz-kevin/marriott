Feature: Validate the number of SNAs on My Account screen
"""
Given: Member with active SNAs launches the Marriott Bonvoy App
And:    Member signs into the App
When: Member clicks on My account screen
Then:  Member should see the correct SNA count being displayed on Suite Night Awards section
"""

  @NuaUser
  Scenario: Main Process
    Given in wallet page
    When go to reward page on wallet page
    Then check the NUA is displayed
