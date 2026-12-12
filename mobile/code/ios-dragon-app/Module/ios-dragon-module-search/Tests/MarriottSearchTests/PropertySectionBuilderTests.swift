//
//  PropertySectionBuilderTests.swift
//  MarriottSearchTests
//

import Common
import Foundation
import Testing
@testable import MarriottSearch

struct PropertySectionBuilderTests {
    private func calendarDay(_ year: Int, _ month: Int, _ day: Int) -> Date {
        try! LocalDate(year: year, month: month, day: day).startDate(in: .gmt8)
    }

    private func property(
        id: String,
        start: Date,
        end: Date,
        amount: Int
    ) -> GroupsReslinkEvent.Property {
        GroupsReslinkEvent.Property(
            propertyId: id,
            blockId: id,
            name: id,
            bookingCodes: ["GRP"],
            availableStartDate: start,
            availableEndDate: end,
            bookingEndDate: nil,
            startingRate: .init(currencyCode: "CNY", amount: amount, decimalPlaces: 0),
            starRating: nil,
            reviewCount: nil,
            primaryImageURL: nil
        )
    }

    @Test func groupsPropertiesByAvailableDates() {
        let startA = calendarDay(2026, 11, 22)
        let endA = calendarDay(2026, 11, 25)
        let startB = calendarDay(2026, 12, 1)
        let endB = calendarDay(2026, 12, 3)

        let sections = PropertySectionBuilder.sections(from: [
            property(id: "A1", start: startA, end: endA, amount: 900),
            property(id: "A2", start: startA, end: endA, amount: 800),
            property(id: "B1", start: startB, end: endB, amount: 700),
        ])

        #expect(sections.count == 2)
        #expect(sections[0].properties.map(\.propertyId) == ["A2", "A1"])
        #expect(sections[1].properties.map(\.propertyId) == ["B1"])
    }

    @Test func sortsSectionsByStartAscendingThenEndDescending() {
        let sections = PropertySectionBuilder.sections(from: [
            property(
                id: "later-start",
                start: calendarDay(2026, 12, 1),
                end: calendarDay(2026, 12, 5),
                amount: 100
            ),
            property(
                id: "earlier-longer",
                start: calendarDay(2026, 11, 22),
                end: calendarDay(2026, 11, 30),
                amount: 200
            ),
            property(
                id: "earlier-shorter",
                start: calendarDay(2026, 11, 22),
                end: calendarDay(2026, 11, 25),
                amount: 300
            ),
        ])

        #expect(sections.map(\.id).count == 3)
        #expect(sections[0].properties.first?.propertyId == "earlier-longer")
        #expect(sections[1].properties.first?.propertyId == "earlier-shorter")
        #expect(sections[2].properties.first?.propertyId == "later-start")
    }
}

struct PropertySectionFormatterTests {
    private func calendarDay(_ year: Int, _ month: Int, _ day: Int) -> Date {
        try! LocalDate(year: year, month: month, day: day).startDate(in: .gmt8)
    }

    @Test func sectionTitleUsesMonthDayWhenBothDatesAreInCurrentYear() {
        let title = PropertySectionFormatter.sectionTitle(
            start: calendarDay(2026, 11, 22),
            end: calendarDay(2026, 11, 25)
        )
        #expect(title.contains("11月22日"))
        #expect(title.contains("11月25日"))
        #expect(!title.contains("2026年"))
    }

    @Test func sectionTitleIncludesYearWhenEitherDateIsOutsideCurrentYear() {
        let title = PropertySectionFormatter.sectionTitle(
            start: calendarDay(2025, 12, 29),
            end: calendarDay(2026, 1, 29)
        )
        #expect(title.contains("2025年12月29日"))
        #expect(title.contains("2026年1月29日"))
    }
}
