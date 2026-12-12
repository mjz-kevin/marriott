Feature: Verify ADDRESS LINE 1 and CITY fields are marked as Optional in booking flow for Guest users
"""
  ***Check this for CN domain only*

  Given: Guest user (Not signed-in) tries to make a booking and navigates to Review Reservation page

  And: User taps on Guest Info section to guest info edit page

  And: User will see Address Line 1 & City fields are displayed as Optional choices, UI show as below:

  * Address Line 1: 街道地址（可选）
  * City: 城市（可选）

  Then: User leaves the Address Line 1 & City, and other Optional fields blank, and only fill in the Required fields, and taps on Save button

  And: User will be able to go back to Review Reservation screen successfully

  And: User will see there is no Address/City info displaying under Guest Info section

  And: User should be able to continue to complete the booking successfully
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
    Then in property [<property>] room [<room>] rate [<rate>] reservation review page
    Given in reservation review page
    When go to guest info on reservation review page
    Then in reservation review guest info page
    Then check option fields text on reservation review guest info page
    When input required fields on reservation review guest info page
    Then in reservation review page
    Then check guest info completed on reservation review guest info page

    Examples:
      | location | property    | room       | rate       |
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | 灵活退改房价 |
#      | 三亚       | 三亚福朋喜来登酒店   | 高级城景房, 客房, 1 张特大床, 城景, 高层 | 双人早餐房价     |