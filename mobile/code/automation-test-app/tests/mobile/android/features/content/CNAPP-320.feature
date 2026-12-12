Feature:[Android]|HomePage | Validate Redesign Skeleton in Member Prompt
"""
Given: Users Search for a reservation while signed out

When: Select any room and a member-only rate

Then: Prompt should appear once you click on the member-only rate, the redesigned Skeleton should be pre-load/ display to the user as following attachment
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