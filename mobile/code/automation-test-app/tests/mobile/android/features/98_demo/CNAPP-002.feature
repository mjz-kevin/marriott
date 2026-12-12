Feature: Check Property List

  @mockAPI @needRecord
  Scenario: Check Property List by Mock
    Given setup mitmproxy rule mockLowestRateNormalRule
    Given in home page
    When find hotel by location=三亚
    Then the property list page is displayed
    Then the first property name is [上海张江海科雅乐轩酒店]

  Scenario: Check Property List by not Mock
    Given in home page
    When find hotel by location=三亚
    Then the property list page is displayed
    Then the first property name is [上海张江海科雅乐轩酒店]


  Scenario Outline: Check Property List by Visual
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Then visual check property card first result on property list page

    Examples:
      | location |
      | 上海       |
      | 三亚       |
