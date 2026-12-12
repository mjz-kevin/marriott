Feature:Verify Hong Kong, Taiwan & Macau cities are correctly displayed in the pick list
"""
*Scenario: Verify Hong Kong, Taiwan & Macau are correctly displayed in the pick list*

Given: User launches CN App
And: User taps on the location field on Home tab
And: User taps on the entry point "全国城市查找" in the location input screen
Then: The City Pick List will be displayed

And: User sees 'Hong Kong' is labelled as just ‘Hong Kong (香港)’
And: Anything else related to Hong Kong will not be seen in the list, e.g. “Hong Kong,China” (“香港,中国”)  or “Hong Kong, Hong Kong” (“香港岛,香港”)

And: User sees 'Macau' is labelled as just 'Macau (澳门)'
And: Anything else related to Macau will not be seen in the list, e.g. ’Macau, China (澳门，中国)’ or ‘Macau, Macau (澳门，澳门)‘


\**A note for Taiwan only:
Taiwan is identified as a province in GC and we need to display cities inside Taiwan instead

And: User sees each city of Taiwan is labelled correctly in the list
e.g. ‘Taipei（台北）’, ‘Xinzhu (新竹)’, Gaoxiong (高雄), Penghu (澎湖), Taizhong (台中), Tainan (台南), Taidong (台东), Taoyuan (桃园)
And: User will not see "Taiwan" appear after each city, e.g. ‘Taipei, Taiwan (台北，台湾)’
And: User will not see "Taiwan" appear separately in the list as well
"""

  @GuestUser
  Scenario: Main Process
    Given in home page
    When go to location page on home page
    Then in location page
    When swipe to city pick list view on location page
    Then check city pick list cities=[香港] on location page
    But check city=[香港,中国] not in city pick list on location page
    Then check city pick list cities=[澳门] on location page
    But check city=[澳门,中国] not in city pick list on location page
    Then check city pick list cities=[台北,台中,台南,台东,新竹,高雄,澎湖,桃园] on location page
    But check cities=[台湾] not in city pick list on location page
    But check city=[台北,台湾] not in city pick list on location page