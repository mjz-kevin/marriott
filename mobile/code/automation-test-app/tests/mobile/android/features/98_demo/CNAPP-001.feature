Feature: Make Reservation
  Login → Organic Search → Hotel Detail → Make reservation → Trips → Cancel reservation

  @MemberUser
  Scenario Outline: Make Reservation by Member User
    Given in home page
    When find hotel by location=<location>
    Then the property list page is displayed
    Given scroll down to find hotel [<property>] on property list page
    When click property name [<property>] on property list page
    Then in property [<property>] detail page
    Given in property detail page
    When go to rate list page on property detail page
    Then in [<property>] rate list page
    Given in rate list page
    When select room [<room>] and rate [<rate>]
    Then in property [<property>] room [<room>] rate [<rate>] reservation review page
    Given in reservation review page
    When reservation confirm on reservation review page
    Then in property [<property>] room [<room>] reservation confirm page
    Given in reservation confirm page
    When done on reservation confirm page
    Then current reservation in trips page
    Given in trips page
    When select current reservation in trips page
    Then in property [<property>] reservation view page
    Given in reservation view page
    When cancel reservation on reservation view page
    Then current canceled reservation in trips page

    Examples:
      | location | property    | room       | rate       |
      | 上海       | 上海张江海科雅乐轩酒店 | 客房, 1 张特大床 | 会员房价 灵活退改， |
#      | 三亚       | 三亚福朋喜来登酒店   | 高级城景房, 客房, 1 张特大床, 城景, 高层 | 双人早餐房价     |