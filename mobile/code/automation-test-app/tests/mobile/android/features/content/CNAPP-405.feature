Feature:CN | Browser Mode | Validate the floating message will not disappear when user to scroll left and right to check all the brands
"""
Given: User has just install the app
And: User launches the app

Then: Welcome Nudge and Privacy Statement Acceptance with two CTAs "I agree" and "I disagree" display
And: User clicks on the "I disagree" button

Then: Browse mode message notification pop-up
When: User clicks on the "进入浏览模式"
Then: User will be navigate to the browser mode page

And: user to scroll up and down to check all the brands
Enable user to scroll up and down to check all the brands

And a floating message always hover at the bottom
"请同意隐私政策后查看更多精彩内容" with agree CTA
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
    When scroll up
    Then check float message is displayed in browser mode on landing page
    When scroll up to bottom
    Then check float message is displayed in browser mode on landing page
    When scroll down
    Then check float message is displayed in browser mode on landing page
    