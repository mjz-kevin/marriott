Feature:Verify that New credit card is added when user updates the Existing card details with new card number While making Reservation
"""
Given User is on Edit CREDIT Card Screen
When User edit the card number, Card Type and Expiration date
AND TAP on the Save
Then Credit card is updated with new number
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
    When go to payment info on reservation review page
    Then in reservation review payment info page
    When modify payment info on reservation review payment info page
    Then in reservation review page
    # todo
