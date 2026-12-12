Feature: Validate Hotel Rate Details on Review Reservation Screen
"""
*Pre Condition:* User signs into the Marriott Bonvoy App with valid user id and password

*Given* User has selected location, dates and rates and taps on Find Hotels
*When* User navigates to the Search results screen
*And*  User selects a hotel and taps on View Rates
*And*  User navigates to the Rate list Menu screen
*And  *Available room rates are displayed in ascending order with a line divider
*And * User selects a room type and navigates to the Review Reservation screen
*And*  Review Reservation screen displays the Summary of charges and all other info
*And * User taps the Rate details which is displayed above the Summary of charges section
*Then* Rate details screen should get displayed with the detailed information on the Rate Policy, Modify Reservation Policy and Cancellation Policy
"""

  @MemberUser
  Scenario Outline: Main Process
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] on property list page
    When click property name [<property>] on property list page
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page on property detail page
    Then in [<property>] rate list page
    Then check rate order on rate list page
    Given in rate list page
    When select room [<room>] and rate [<rate>]
    Then in property [<property>] room [<room>] rate [<rate>] reservation review page
    Then check cost total on reservation review page

    Examples:
      | location | property    | room       | rate       |
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | 会员房价 灵活退改， |
