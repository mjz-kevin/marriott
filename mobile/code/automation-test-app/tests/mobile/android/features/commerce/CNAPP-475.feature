Feature: [Android]|Shop - Hotel Transit| Validate UI identical to legacy Android UI
"""
  Given: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123

When: Users book a reservation

And: Users Search for Hotel

And: Users click on Select Room

And: Users click on Hotel Details

And: Users click on Parking & Transit

Then: The Parking & Transit page should be displayed, and the UI should be identical to legacy Android UI
"""

  Scenario: Main Process
    Given in home page
    When find hotel by destination=上海宝格丽酒店
    Then the property list page is displayed
    Given scroll down to find hotel [上海宝格丽酒店] on property list page
    When click property name [上海宝格丽酒店] on property list page
    Then in property detail page
    Given explore item [停车与交通] is displayed on property detail page
    When click explore item [停车与交通] on property detail page
    Then check explore item [停车与交通] page display correctly on property detail page
    Then check text [机场] in page
    Then check text [汽车站] in page
    Then check text [酒店内停车] in page
    Then check explore item feature [机场] display correctly on property detail page
    Then visual check explore item feature [机场] on property detail page
