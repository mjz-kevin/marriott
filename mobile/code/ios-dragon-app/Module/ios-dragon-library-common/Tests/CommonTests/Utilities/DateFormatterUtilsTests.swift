//
//  DateFormatterUtilsTests.swift
//  Common
//
//  Created by Ethan on 2025/10/30.
//

import Foundation
import Testing
@testable import Common

@Suite("DateFormatterUtilsTests")
struct DateFormatterUtilsTests {

    private let referenceDate = DateFormatter.date(string: "2025-03-15", format: .medium(.hyphen))!
    private let referenceDateTime = DateFormatter.date(
        string: "2025-03-15 14:30:00",
        format: .mediumDateMediumTime
    )!

    @Test
    func testDateFormatter() {
        var date = DateFormatter.date(string: "03232025", format: .compactDate)
        #expect(date?.description == "2025-03-23 00:00:00 +0000")
        date = DateFormatter.date(string: "12/2018", format: .monthYear)
        #expect(date?.description == "2018-12-01 00:00:00 +0000")
        date = DateFormatter.date(string: "星期一 03/12/18", format: .weekDate)
        #expect(date?.description == "2018-12-03 00:00:00 +0000")
        date = DateFormatter.date(string: "Monday 03/12/18", format: .weekDate, locale: "en_US")
        #expect(date?.description == "2018-12-03 00:00:00 +0000")
        date = DateFormatter.date(string: "2018-12-03 23:35", format: .mediumDateShortTime)
        #expect(date?.description == "2018-12-03 23:35:00 +0000")
        date = DateFormatter.date(string: "2018-12-03 23:35:55 GMT", format: .mediumDateLongLongTime)
        #expect(date?.description == "2018-12-03 23:35:55 +0000")
        date = DateFormatter.date(string: "2018-12-03 23:35:55 GMT+8", format: .mediumDateLongLongTime, timeZone: .gmt8)
        #expect(date?.description == "2018-12-03 15:35:55 +0000")
        date = DateFormatter.date(string: "03.12.2018 23:35:55.000", format: .mediumDateDotLongTime)
        #expect(date?.description == "2018-12-03 23:35:55 +0000")
        date = DateFormatter.date(string: "2018-12-03 14:31:27:123", format: .mediumDateLongTime)
        #expect(date?.description == "2018-12-03 14:31:27 +0000")
        date = DateFormatter.date(string: "2018-12-03T14:31:27+0000", format: .iso8601MediumDateMediumTime)
        #expect(date?.description == "2018-12-03 14:31:27 +0000")
        date = DateFormatter.date(string: "2018-12-03T14:31:27+0800", format: .iso8601MediumDateMediumTime, timeZone: .gmt8)
        #expect(date?.description == "2018-12-03 06:31:27 +0000")
        date = DateFormatter.date(string: "2018-12-03T14:31:27.000+0000", format: .iso8601MediumDateLongTime)
        #expect(date?.description == "2018-12-03 14:31:27 +0000")
    }

    @Test
    func testWireDateFormatRawValues() {
        #expect(DateFormat.medium(.slash).rawValue == "yyyy/MM/dd")
        #expect(DateFormat.medium(.hyphen).rawValue == "yyyy-MM-dd")
        #expect(DateFormat.custom("yyyy.M.d").rawValue == "yyyy.M.d")
        #expect(DateFormat.custom("MM-dd").rawValue == "MM-dd")
        #expect(DateFormat.mediumDate.rawValue == "yyyy-MM-dd")
    }

    @Test
    func testWireDateFormatString() {
        #expect(
            DateFormatter.string(date: referenceDate, format: .medium(.slash)) == "2025/03/15"
        )
        #expect(
            DateFormatter.string(date: referenceDate, format: .medium(.slash), timeZone: .gmt8) == "2025/03/15"
        )
        #expect(
            DateFormatter.string(date: referenceDate, format: .custom("yyyy.M.d")) == "2025.3.15"
        )
        #expect(
            DateFormatter.string(date: referenceDate, format: .custom("MM-dd")) == "03-15"
        )
        #expect(
            DateFormatter.string(
                date: referenceDateTime,
                format: .custom("yyyy-MM-dd'+'HH:mm:ss")
            ) == "2025-03-15+14:30:00"
        )
        #expect(
            DateFormatter.stringFromLocalizedTemplate(
                date: referenceDate,
                format: .tinyDate,
                timeZone: .utc,
                locale: Locale(identifier: "en_US_POSIX")
            ) == "Mar 15, 2025"
        )
    }

    @Test
    func testWireDateFormatParse() {
        #expect(
            DateFormatter.date(string: "2025/03/15", format: .medium(.slash))?.description == referenceDate.description
        )
        #expect(
            DateFormatter.date(string: "2025.3.15", format: .custom("yyyy.M.d"))?.description == referenceDate.description
        )
        #expect(
            DateFormatter.date(string: "03-15", format: .custom("MM-dd")) != nil
        )
        #expect(
            DateFormatter.date(
                string: "2025-03-15+14:30:00",
                format: .custom("yyyy-MM-dd'+'HH:mm:ss"),
                locale: "en_US_POSIX"
            )?.description == referenceDateTime.description
        )
    }

    @Test
    func testMediumHyphenRoundTrip() {
        let formatted = DateFormatter.string(date: referenceDate, format: .medium(.hyphen))
        #expect(formatted == "2025-03-15")

        let parsed = DateFormatter.date(string: "2025-03-15", format: .medium(.hyphen))
        #expect(parsed != nil)
    }

    @Test
    func testSlashYearMonthDayTimeZoneDifference() {
        let boundaryDate = DateFormatter.date(
            string: "2025-03-15 18:00:00",
            format: .mediumDateMediumTime,
            timeZone: .utc
        )!

        #expect(
            DateFormatter.string(date: boundaryDate, format: .medium(.slash), timeZone: .utc) == "2025/03/15"
        )
        #expect(
            DateFormatter.string(date: boundaryDate, format: .medium(.slash), timeZone: .gmt8) == "2025/03/16"
        )
    }
}
