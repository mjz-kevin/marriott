//
//  RateCategoryTests.swift
//  CommonDataTests
//

import Testing
@testable import CommonData

struct RateCategoryTests {
    @Test func clusterValueReturnsClusterCode() {
        let category = Rate.Category.cluster(value: "IBM", desc: "IBM CORPORATE RATES")

        #expect(category.value == "IBM")
    }

    @Test func clusterDescReturnsDescriptionWhenPresent() {
        let category = Rate.Category.cluster(value: "IBM", desc: "IBM CORPORATE RATES")

        #expect(category.desc == "IBM CORPORATE RATES")
    }

    @Test func clusterDescFallsBackToValueWhenDescriptionMissing() {
        let category = Rate.Category.cluster(value: "IBM")

        #expect(category.desc == "IBM")
    }

    @Test func nonClusterCategoriesReturnNilForValueAndDesc() {
        #expect(Rate.Category.standard.value == nil)
        #expect(Rate.Category.standard.desc == nil)
    }
}
