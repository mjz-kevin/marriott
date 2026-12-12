Feature: [Android]|Search Results| Validate First property card will be shown on map view
"""
Given: Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123

When: Users click on the search bar
And: Users input a city or hotel name. e.g Shanghai

When: Users select a date and click on book button
And: Users click on search hotel button
Then: Users will view search results in list
*Note: Remember the first property card display in the list view

When: Users scroll down until the property disappears
And: Map view will display to the user
Then: The first property card display in the list view that will display firstly in the map view as well

When: Users swipe the card to the right and left
And: It will direct to the next or last property card.

When: Users taps any random pin on map
And: Users will be able to view the corresponding property card on screen together with the rest of cards.

When: Users click on the space on map view
And: Users click on the "List 列表" button
Then: Users will be back to the list view
*Note: Remember the first property card display in the list view

When: Users tap ‘Map’ overlay button under List view
Then: It will switch to Map view without any property card showed and keep last focus

When: Users swipe the card to the right and left
And: It will direct to the next or last property card.

When: Users taps any random pin on map
And: Users will be able to view the corresponding property card on screen together with the rest of cards.
"""

  @MemberUser@Skip
  Scenario: Main Process
    Given in home page
    When find hotel by destination=上海宝格丽酒店
    Then the property list page is displayed
    Then the first property name is [上海宝格丽酒店]
    When scroll down to map view on property list page
    Then in map view on property list page
    Then property [上海宝格丽酒店] in map view on property list page
    # todo