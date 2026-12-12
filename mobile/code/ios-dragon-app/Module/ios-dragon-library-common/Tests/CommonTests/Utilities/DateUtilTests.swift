//
//  DateUtilTests.swift
//  Common
//
//  Created by Ethan on 2025/11/6.
//

import Foundation
import Testing
@testable import Common

@Suite("DateUtilTests")
struct DateUtilTests {

    private let locale = Locale(identifier: "en_US")
    private let referenceDate = DateFormatter.date(string: "2025-03-15", format: .medium(.hyphen))!
    private let endDate = DateFormatter.date(string: "2025-03-20", format: .medium(.hyphen))!

    @Test
    func testDaysBetweenDates() throws {
        let nextMondyString = "星期一 17/12/18"
        let todayString = "星期三 12/12/18"
        let expecedValue = 5

        if let nextMonday = DateFormatter.date(string: nextMondyString, format: .weekDate),
            let today = DateFormatter.date(string: todayString, format: .weekDate) {
            #expect(Date.daysBetweenDates(start: today, end: nextMonday) == expecedValue)
        } else {
            throw TestError.invalidInput
        }
    }

    @Test
    func testMarriottDateUIPresetsViaFormatted() throws {
        let stay = try MarriottDate(wire: "2025-03-15", as: .yyyyMMdd)
        let instant = MarriottDate(instant: referenceDate)
        let end = try MarriottDate(wire: "2025-03-20", as: .yyyyMMdd)

        // Locale-sensitive presets use ``DateFormatter/chinaLocale`` (`zh_CN`) by default.
        #expect(try stay.formatted(.monthDayNumeric) == "3/15")
        #expect(try stay.formatted(.yearMonth) == "2025/3")
        #expect(try stay.formatted(.yearMonthDayAbbreviated) == "2025年3月15日")
        #expect(try stay.formatted(.monthWideYear) == "2025年3月")
        #expect(try stay.formatted(.longDate) == "2025年3月15日")
        #expect(try stay.formatted(.shortDate) == "2025/3/15")
        #expect(try instant.formatted(.chineseMonthDay).contains("15"))

        let stayInterval = (referenceDate..<endDate).formatted(
            DateDisplayFormat.stayIntervalMonthDay.locale(locale)
        )
        #expect(stayInterval == (referenceDate..<endDate).formatted(.interval.month(.abbreviated).day().locale(locale)))
        _ = end
    }

    @Test
    func testTimeZoneConstants() {
        #expect(TimeZone.utc.secondsFromGMT() == 0)
        #expect(TimeZone.gmt8.secondsFromGMT() == 28_800)
        #expect(TimeZone.gmt.secondsFromGMT() == 0)
    }

    @Test
    func testMarriottDateChineseCalendarDayPatterns() throws {
        let value = try MarriottDate(wire: "2025-03-15", as: .yyyyMMdd)
        #expect(try value.formatted(.chineseMonthDay) == "3月15日")
        #expect(try value.formatted(.chineseMonthDayWeekday) == "3月15日，星期六")
        #expect(try value.formatted(.chineseYearMonthDay) == "2025年3月15日")
        #expect(try value.formatted(.custom(.medium(.hyphen)), timeZone: .gmt) == "2025-03-15")
    }
}

private enum TestError: Error {
    case invalidInput
}
