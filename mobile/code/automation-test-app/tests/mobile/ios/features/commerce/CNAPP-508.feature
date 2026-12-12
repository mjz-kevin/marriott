# -*- coding: utf-8 -*-
Feature: Search with Multiple Special Rates
  Jira: CNAPP-508
  Aligned with APP-8434: apply multiple special rates then search

  @MemberUser @regression
  Scenario Outline: Search properties with multiple special rates
    Given in home page
    When select special rates <rates> on home page
    And find hotel by location=<location>
    Then the property list page is displayed

    Examples:
      | location | rates              |
      | 上海       | 使用积分,长者优惠    |
