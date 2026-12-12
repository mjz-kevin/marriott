Feature:CN | Browser Mode | Validate the content of browser mode page message notification
"""
Given: User has just install the app
And: User launches the app

Then: Welcome Nudge and Privacy Statement Acceptance with two CTAs "I agree" and "I disagree" display
And: User clicks on the "I disagree" button

Then: Browse mode message notification pop-up
Display the content as
"Title: 温馨提示
Body: 您需同意我们的《使用条款》及《万豪集团中国大陆隐私声明》（合称“万豪政策”）才能使用该应用程序的完整功能。若您不同意万豪政策，您仍然可以使用该应用程序的浏览模式。
Left CTA: 进入浏览模式
Right CTA: 同意万豪政策"
"""

  @resetAPP @onlyLaunchApp
  Scenario: Browser Mode
    Given display privacy policy on landing page
    When disagree privacy policy on landing page
    Then check in disagree privacy policy double confirm on landing page

    