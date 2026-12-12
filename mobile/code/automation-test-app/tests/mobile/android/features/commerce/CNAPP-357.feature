Feature: [Android]|Search Results| Validate rate display for  ‘Use Points’ is selected AND if any rooms are available and not available for Specific Dates Search
"""
Given: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123

When: Users click on the search bar
And: Users input a city or hotel name. e.g Shanghai

When: Users select a date and click on book button
And: Users toggled on points order stay and click on search hotel button
Then: Users will view search results in list

And: Users will be able to see below information in Rate sections

Scenario1 Any rooms are available for point redemption
1.show both Minimum Points needed per stay (Point Amount) and Cheapest Price per night (Cash Amount)
Format of Point Amount
1st line:  {Value of Point Amount}
2nd line: {积分/住宿} (PTS/Stay)
note: point amount has grey background color which is CTA
Format of Cash Amount
All in one line:  {Currency Symbol}{Value of Cash Amount}{ }{Currency label/晚}
Taxes and Fees included (if selected)

point amount on CTA,
cash amount under points amount
cash amount below CTA
Taxes and Fees below cash amount (if selected)

Scenario2 No rooms are available for point redemption
On the same list view, there are some hotels that No rooms are available for point redemption, so it will display following information:
Cash Amount Display on CTA
1st line: {Currency Symbol}{Value of Cash Amount}  -show Cheapest Price per night (Cash Amount) only.
2nd line: {Currency label/晚} (EN: Currency label/Night)
Taxes and Fees below cash amount (if selected)
"""

  @PointUser
  Scenario: Main Process
    Given in home page
    When use point on home page
    When find hotel by destination=上海宝格丽酒店
    Then the property list page is displayed
    Then check hotel rate has point and cash model

