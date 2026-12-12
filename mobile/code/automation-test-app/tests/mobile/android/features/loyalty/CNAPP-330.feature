Feature:For existing user who didn't accept the CN consent in Enrollment before should display on Reservation page.
"""
Scenarios: For existing user who didn't accept the CN consent in Enrollment before should display on Reservation page.

Given: Use the account which did not accept the CN consent in Join page and log in
When: User try to make a reservation in booking page
And: Country select as 'China'
Then: The CN consents should display in reservation page.
When: User change the country as'Vietnam', and then save
And: Change the country back to 'China' again and save again
Then: The CN consent should still display in reservation page.
"""

  @NonCnUser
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
    When scroll up to bottom
    Then check marriott policy for CN on reservation review page