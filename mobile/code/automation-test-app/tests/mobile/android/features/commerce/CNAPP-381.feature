Feature:Verify ADDRESS LINE 1 and CITY fields are marked as Optional in booking flow for Sign-in users

"""
***Check this for CN domain only*

Given: User signs into App with an account already has Address & City saved in profile

And: User tries to make a booking and navigates to Review Reservation page

And: User taps on Guest Info section to guest info edit page

And: User clears the Address Line 1 & City info

Then: User will see Address Line 1 & City fields are displayed as Optional choices, UI show as below:

* Address Line 1: 街道地址（可选）
* City: 城市（可选）

Then: User taps on Save button and back to Review Reservation

And: User will see there is no Address/City info displaying under Guest Info section

Then: User continues to complete the booking

And: User goes to Trips - Booking card - Reservation Details page

Then: User will see there’s no Address/City info displaying under Guest Info section as well
"""
  Background:
    Given have a credit card

  @ProfileUser
  Scenario: Main Process
    Given in home page
    When find hotel by location=上海
    Then the property list page is displayed
    When click first property on property list page
    Then in property detail page
    When go to rate list page on property detail page
    Then in rate list page
    When select first room and first rate
    Then in reservation review page
    When go to guest info on reservation review page
    Then in reservation review guest info page
    When clear option fields on reservation review guest info page
    Then in reservation review page
