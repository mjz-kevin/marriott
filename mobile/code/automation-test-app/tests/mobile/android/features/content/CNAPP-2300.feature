Feature:[Android] | Homepage Revamp| Validate “探索更多精彩” is added
"""
Given: Users open the add and log in with valid credentials

When: Users locate at the homepage
And: Scroll down the bottom
Then: ”探索更多精彩“ located under the recommend for you section

Card 1

Headline: 下次想去哪儿
CTA：探索近期热门目的地
Destination URL: marriott://mobile?fid=discover&tab=ins&section=destination

Card 2

Headline: 现在出发
CTA：今天的专属旅途灵感
Destination URL: marriott://mobile?fid=discover&tab=ins&section=dailyPos

Card 3

Headline: 满足各种旅行需求
CTA：30+酒店品牌供您选择
Destination URL: marriott://mobile?fid=discover&tab=br

When: Users click each of the cards
And: It should direct to the discover correct spot

Note: Apply for both light mode and dark mode
"""


  @MemberUser
  Scenario: Main Process
    Given in home page
    When scroll up to bottom
    Then check explore more banner displayed on home page
    When click explore more banner card 1
    Then in discover-inspiration page
    Given go to home page
    When click explore more banner card 2
    Then in discover-daily-poster page
    Given go to home page
    When click explore more banner card 3
    Then in discover-brands page

