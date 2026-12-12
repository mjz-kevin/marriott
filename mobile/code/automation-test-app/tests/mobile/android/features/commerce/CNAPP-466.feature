Feature: Verify brand unavailability message displayed when the selected brand is not available at the selected location
"""
*Scenario:* Validate the brand cascading message should be displayed correctly on search results view page

*Given* User launches the Marriott Bonvoy App and signs in to the App
*When* User performs a search with locatio and choose a speciific brand (bulgari) for the filter
*And* If the brand is unavailable
Then User see the friendly error message that specific brand is not available.
"""

  @MemberUser
  Scenario: Main Process
    Given in home page
    When find hotel by location=上海
    Then the property list page is displayed
    When choose band [傲途格精选酒店] on property list page
    Then no available room on property list page



    
