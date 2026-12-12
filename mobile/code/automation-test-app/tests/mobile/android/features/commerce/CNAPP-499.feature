Feature:Book Tab - validate the book tab functionality after a fresh installation of the app for a signed out user
"""
*Given* User is in Book tab after fresh installation' as Signed out user.
*When* User enter location and select date to book reservation
*And* User clicks Find Hotels button
*And* User selects a member rate from the RLM page
*Then* User should be displayed with Pop up with a message "This special rate is only available to eligible Marriott Bonvoy members."
*And* Join Marriott Bonvoy CTA button should be displayed
*And* “Sign In” text with arrow appended to it should be displayed
"""

  @GuestUser
  Scenario Outline: Guest user
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] on property list page
    When click property name [<property>] on property list page
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page on property detail page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and rate [<rate>]
    Then check guest need to login on rate list

    Examples:
      | location | property    | room       | rate       |
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | 会员房价 灵活退改， |