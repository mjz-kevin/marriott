//
//  GroupBookingEventDateFormatterTests.swift
//  MarriottSearchTests
//
//  Created by layne on 2026/9/18.
//

import Common
import Foundation
import Testing
@testable import MarriottSearch

struct GroupBookingEventDateFormatterTests {
    private func calendarDay(_ year: Int, _ month: Int, _ day: Int) -> Date {
        try! LocalDate(year: year, month: month, day: day).startDate(in: .gmt8)
    }

    @Test func singleDayWithoutEndDate() {
        let start = calendarDay(2026, 1, 22)
        let text = EventDateFormatter.display(start: start, end: nil)
        #expect(text == "2026年1月22日 周四")
    }

    @Test func sameYearMultiDayRange() {
        let start = calendarDay(2026, 1, 22)
        let end = calendarDay(2026, 1, 29)
        let text = EventDateFormatter.display(start: start, end: end)
        #expect(text == "2026年1月22日 周四 - 1月29日 周四")
    }

    @Test func crossYearRange() {
        let start = calendarDay(2025, 12, 22)
        let end = calendarDay(2026, 1, 29)
        let text = EventDateFormatter.display(start: start, end: end)
        #expect(text == "2025年12月22日 - 2026年1月29日")
    }
}
