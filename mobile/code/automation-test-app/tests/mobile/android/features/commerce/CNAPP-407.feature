Feature:[Android] |Add Hotel Detail, Call and Address Icons on Header| Validate navigation icons can go to Map and navigation page

"""
When: Users open the app and click on trips tab
And: Users will be located at trips page

When: Users click on reservation
And: Users will stay at the trips detail page

Then: There are there icons displayed under the hotel name in order:
hotel icon
call icon
navigation icon
(see attachment)

When: Users click on navigation icon
And: there should be a reminder to user to open in which Map

And: Users select on map tool
Then: Hotel will be displayed in the map(Highlighted)
"""
  Background:
    Given have a trip

  @MemberUser
  Scenario: Main Process
    Given in trips page
    When select first reservation in trips page
    Then  in reservation view page
    When click direction icon on reservation view page
    Then  in map app
