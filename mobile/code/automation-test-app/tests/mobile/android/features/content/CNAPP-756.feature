Feature:[Android]|HomePage | Validate Onboarding Phase One Recipe B Carousel
"""
Given: clean and fresh install the app
When: launch the app
Then: the popup should appear as attachment
"""

  @resetAPP @onlyLaunchApp
  Scenario: Main Process
    Given display privacy policy on landing page
    When agree privacy policy on landing page
    Then in welcome page
