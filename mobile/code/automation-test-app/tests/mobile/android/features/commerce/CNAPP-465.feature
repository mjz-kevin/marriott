Feature: User able to create a multi room booking successfully
"""
Given User is signed into the app
And User searches and selects a location and dates
And User selects # of Rooms as 2 in the Search Options Page
And User continues to Search Results Page
And User taps on "View Rates" button for any property
And user selects a rate from Room & Rates Page
And user lands on the Review Reservation Page
And The Summary of Charges is displayed correctly for both rooms
And the taxes and fees is displayed correctly
And any additional charge is displayed correctly (if applicable only)
And the Cancellation Policy is displayed correctly
When User taps on Book Now button
Then The multi-room reservation should be completed successfully
And the Confirmation Number is displayed on the Reservation Confirmation Page
And the # of Rooms booked is displaye correctly
And the Summary of Charges is displayed correctly on the Reservation Confirmation Page
"""

  @MemberUser
  Scenario Outline: Main Process
    Given in home page
    When switch room[<room_count>] on home page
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
    Then check cost total by room count[<room_count>] on reservation review page
    Then check cancellation policy on reservation review page
    Given in reservation review page
    Given ensure guest and payment on reservation review page
    When reservation confirm on reservation review page
    Then in property [<property>] room [<room>] reservation confirm page
    Then check cost total on reservation confirm page

    Examples:
      | room_count | location | property    | room       | rate       |
      | 2    | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | 会员房价 灵活退改， |

    
