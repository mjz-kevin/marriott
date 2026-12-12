Feature:CN APP | Browse Mode | Validate page UI
"""
GIVEN the user has just downloaded or upgraded to a new version
WHEN the application launches
THEN a 【Reminder nudge】  should pop up to showcase the Mainland China Privacy Statement with two CTAs -"I Agree" and "I disagree"
WEHN the user clicks the "I disagree" button
THEN a notification message with 2 CTAs - "Accept Policy" and "View Only" will pop up
WHEN the user clicks on "View Only" button
THEN the user should be navigated to the Browse Mode page
"""

  @resetAPP @onlyLaunchApp
  Scenario: Browser Mode
    Given display privacy policy on landing page
    When disagree privacy policy on landing page
    Then check in disagree privacy policy double confirm on landing page
    When go to browser mode on landing page
    Then in browser mode page
    And visual check brand type [奢华] image in browser mode on landing page
    And visual check brand type [高端] image in browser mode on landing page
    And visual check brand type [精选] image in browser mode on landing page
    And visual check brand type [中端] image in browser mode on landing page
    And visual check brand type [长住] image in browser mode on landing page
    When scroll down to top
    Then check float message is displayed in browser mode on landing page

    