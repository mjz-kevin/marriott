Feature:[Android]|Loyalty - Profile - Preferences [9]| Validate UI identical to legacy Android UI
"""
Given: Non-Ambassador Elite Users log in with valid credentials and will be direct to the homepage
431131608/Marriott123

When: Users click on the 'Accounts'
And: Users click on the 'Preferences'
Then: The Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to preferences page and click on the 'Interests and Passions'
Then: The Interests and Passions page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Interests and Passions page and click on the 'Spa'
Then: The Spa page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Interests and Passions page and click on the 'Golf'
Then: The Golf page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Interests and Passions page and click on the 'Activities'
Then: The Activities page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Interests and Passions page and click on the 'Fitness'
Then: The Fitness page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to preferences page and click on the 'Food and Beverage'
Then: The Food and Beverage page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Food and Beverage page and click on the 'Food'
Then: The Food page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Food and Beverage page and click on the 'Dietary Preferences'
Then: The Dietary Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Food and Beverage page and click on the 'Beverages'
Then: The Beverages page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Food and Beverage page and click on the 'Beer, Wine and Spirits'
Then: The Beer, Wine and Spirits page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to preferences page and enter to the 'Room Preferences'
Then: The Room Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to the Room Preferences page
And: Users select 'Feather-free room' and 'Extra feather pillows' at the same time
And: Users click on the 'save' button
Then: An error message should be displayed

When: Users back to preferences page and enter to the 'Earn Preferences'
Then: The Earn Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to preferences page and enter to the 'Communication Preferences'
Then: The communication Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to preferences page and enter to the 'Folio Delivery'
Then: The Folio Delivery page should be displayed as attachment, and the UI should be identical to legacy Android UI


Given: Ambassador Elite Users log in with valid credentials and will be direct to the homepage
536380886/Marriott123

When: Users click on the 'Accounts'
And: Users click on the 'Preferences'
And: Users click on the 'Ambassador Elite Preferences'
Then: The Ambassador Elite Preferences page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to Ambassador Elite Preferences page
And: Users click on the 'Person Info'
Then: The Person Info page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to personal info page and click on the 'Children'
Then: the Children page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users enter to personal info page and click on the 'Pets'
Then: the Pets page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to Ambassador Elite Preferences page and click on the 'Ambassador Service'
Then: the Ambassador Service page should be displayed as attachment, and the UI should be identical to legacy Android UI

When: Users back to Ambassador Elite Preferences page and click on the 'Experiences'
Then: the Experiences page should be displayed as attachment, and the UI should be identical to legacy Android UI
"""

  @ProfileUser
  Scenario: Non-Ambassador User
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    When go to preference page on account-profile page
    Then in account-preference page
    And visual check on account-preference page
    When go to interests&passions page on account-preference page
    Then in interests&passions page
    When go to spa page on interests&passions page
    Then in interests-spa page
    And visual check on interests-spa page
    Given click back button
    When go to golf page on interests&passions page
    Then in interests-golf page
    And visual check on interests-golf page
    Given click back button
    When go to activity page on interests&passions page
    Then in interests-activity page
    And visual check on interests-activity page
    Given click back button
    When go to fitness page on interests&passions page
    Then in interests-fitness page
    And visual check on interests-fitness page
    Given click back button
    And click back button
    And in account-preference page
    When go to food&beverage page on account-preference page
    Then in food&beverage page
    When go to food page on food&beverage page
    Then in food&beverage-food page
    And visual check on food&beverage-food page
    Given click back button
    When go to dietary page on food&beverage page
    Then in food&beverage-dietary page
    And visual check on food&beverage-dietary page
    Given click back button
    When go to beverage page on food&beverage page
    Then in food&beverage-beverage page
    And visual check on food&beverage-beverage page
    Given click back button
    When go to wine page on food&beverage page
    Then in food&beverage-wine page
    And visual check on food&beverage-wine page
    Given click back button
    And click back button
    And in account-preference page
    When go to room-preference page on account-preference page
    Then in room-preference page
    And visual check on room-preference page
    When request feather-free room and Extra feather pillows on room-preference page
    Then check error message displayed on room-preference page
    Given click back button
    And in account-preference page
    When go to earn&reward page on account-preference page
    Then in earn&reward-preference page
    And visual check earn&reward-preference page
    Given click back button
    And in account-preference page
    When go to communication page on account-preference page
    Then in communication-preference page
    And visual check communication-preference page
    Given click back button
    And in account-preference page
    When go to folio-delivery page on account-preference page
    Then in folio-delivery-preference page
    And visual check folio-delivery-preference page



  @AmbassadorUser
  Scenario: Ambassador User
    Given in account page
    When go to profile page on account page
    Then in account-profile page
    When go to preference page on account-profile page
    Then in account-preference page
    And visual check on account-preference page
    When go to ambassador-preference page on account-preference page
    Then in ambassador-preference page
    And visual check on ambassador-preference page
    When go to personal-info page on ambassador-preference page
    Then in ambassador-personal-info page
    And visual check on ambassador-personal-info page
    When go to children page on ambassador-personal-info page
    Then in ambassador-children page
    And visual check on ambassador-children page
    Given click back button
    When go to pets page on ambassador-personal-info page
    Then in ambassador-pets page
    And visual check on ambassador-pets page
    Given click back button
    And click back button
    When go to ambassador-service page on ambassador-preference page
    Then in ambassador-service page
    And visual check on ambassador-service page
    Given click back button
    When go to ambassador-experiences page on ambassador-preference page
    Then in ambassador-experiences page
    And visual check on ambassador-experiences page

