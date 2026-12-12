//
//  LocalDateTests.swift
//  Common
//

import Foundation
import Testing
@testable import Common

@Suite("LocalDateTests")
struct LocalDateTests {

    @Test
    func startDateDefaultsToGMTMidnight() throws {
        let day = try LocalDate(year: 2025, month: 3, day: 15)
        let start = day.startDate()
        let gmtStart = day.startDate(in: .gmt)

        #expect(start == gmtStart)
        #expect(Calendar.shared.gregorianGMT.isDate(start, inSameDayAs: gmtStart))

        guard let western = TimeZone(identifier: "America/Los_Angeles") else { return }
        let localMidnight = day.startDate(in: western)
        if western.secondsFromGMT() < 0 {
            #expect(start != localMidnight)
        }
    }
}
