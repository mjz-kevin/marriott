//
//  MarriottDateTests.swift
//  Common
//

import Foundation
import Testing
@testable import Common

@Suite("MarriottDateTests")
struct MarriottDateTests {

    // MARK: - Fixtures

    private static let stayWire = "2025-03-15"
    private static let stayDay = try! LocalDate(year: 2025, month: 3, day: 15)

    private func stay() throws -> MarriottDate {
        try MarriottDate(wire: Self.stayWire, as: .yyyyMMdd)
    }

    private func withWesternDefaultTimeZone<T>(_ body: () throws -> T) rethrows -> T {
        guard let western = TimeZone(identifier: "America/Los_Angeles") else {
            Issue.record("Missing America/Los_Angeles")
            return try body()
        }
        let previous = TimeZone.ReferenceType.default
        TimeZone.ReferenceType.default = western
        defer { TimeZone.ReferenceType.default = previous }
        return try body()
    }

    // MARK: - init(wire:as:)

    @Test
    func initWireYyyyMMddCalendarDay() throws {
        let value = try stay()
        #expect(value.kind == .calendarDay)
        #expect(value.year == 2025)
        #expect(value.month == 3)
        #expect(value.day == 15)
        #expect(value.calendarDayComponents() == (2025, 3, 15))
    }

    @Test
    func initWireYyyyMMddTrimsWhitespace() throws {
        let value = try MarriottDate(wire: "  2025-03-15 \n", as: .yyyyMMdd)
        #expect(value.day == 15)
    }

    @Test
    func initWireYyyyMMddRejectsGarbage() {
        expectUnparseable(wire: "not-a-date", profile: .yyyyMMdd)
    }

    @Test
    func initWireYyyyMMddRejectsBlank() {
        expectUnparseable(wire: "   ", profile: .yyyyMMdd)
    }

    @Test
    func initWireIsoInstant() throws {
        let value = try MarriottDate(wire: "2018-12-03T14:31:27+0000", as: .isoInstant)
        #expect(value.kind == .instant)
        #expect(value.calendarDayComponents() == nil)
        #expect(value.year == nil)
        #expect(value.asInstant() != nil)
    }

    @Test
    func initWireIsoInstantRejectsGarbage() {
        expectUnparseable(wire: "not-iso", profile: .isoInstant)
    }

    @Test
    func initWireCompactMMDDYYYY() throws {
        let value = try MarriottDate(wire: "03152025", as: .compactMMDDYYYY)
        #expect(value.kind == .calendarDay)
        #expect(value.year == 2025)
        #expect(value.month == 3)
        #expect(value.day == 15)
    }

    @Test
    func initWireCompactRejectsWrongShape() {
        expectUnparseable(wire: "20250315", profile: .compactMMDDYYYY)
    }

    @Test
    func initWireNaiveDateTimeCalendarDay() throws {
        let value = try MarriottDate(wire: "2025/12/04", as: .naiveDateTime(timeZone: .gmt8))
        #expect(value.kind == .calendarDay)
        #expect(value.year == 2025)
        #expect(value.month == 12)
        #expect(value.day == 4)
    }

    @Test
    func initWireNaiveDateTimeZonedWallClock() throws {
        let value = try MarriottDate(
            wire: "2025-03-15 14:30:00",
            as: .naiveDateTime(timeZone: .gmt8)
        )
        #expect(value.kind == .zonedLocalDateTime)
        #expect(value.year == 2025)
        #expect(value.hour == 14)
        #expect(value.minute == 30)
        #expect(value.timeZone == .gmt8)
    }

    @Test
    func initWireNaiveDateTimeIsoBecomesZoned() throws {
        let value = try MarriottDate(
            wire: "2018-12-03T14:31:27+0000",
            as: .naiveDateTime(timeZone: .gmt8)
        )
        #expect(value.kind == .zonedLocalDateTime)
        #expect(value.hour != nil)
    }

    @Test
    func autoParseCalendarDayAndDelimiters() throws {
        let wires = [
            "2025-03-15", "2025/03/15", "2025.03.15", "2025_03_15",
            "2025|03|15", "2025 03 15", "2025:03:15", "20250315",
        ]
        for wire in wires {
            let value = try MarriottDate(wire: wire, as: .auto())
            #expect(value.kind == .calendarDay)
            #expect(value.year == 2025)
            #expect(value.month == 3)
            #expect(value.day == 15)
        }
    }

    @Test
    func autoParseIsoInstantWithoutNaiveZone() throws {
        let value = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .auto())
        #expect(value.kind == .instant)
    }

    @Test
    func autoParseNaiveWithZone() throws {
        let value = try MarriottDate(
            wire: "2025-03-15 14:30:00",
            as: .auto(timeZoneIfNaive: .gmt8)
        )
        #expect(value.kind == .zonedLocalDateTime)
    }

    @Test
    func autoParseNaiveRequiresTimeZone() {
        expectMissingTimeZone(wire: "2025-03-15 14:30:00")
    }

    @Test
    func autoRejectsUnknownWire() {
        expectUnparseable(wire: "not-a-parseable-wire", profile: .auto())
    }

    // MARK: - Other inits

    @Test
    func initYearMonthDay() throws {
        let value = try MarriottDate(year: 2025, month: 3, day: 15)
        #expect(value.kind == .calendarDay)
        #expect(value.year == 2025)
    }

    @Test
    func initYearMonthDayFromStayComponents() throws {
        let value = try MarriottDate(year: 2025, month: 3, day: 15)
        #expect(value.calendarDayComponents() == (2025, 3, 15))
    }

    @Test
    func initInstant() throws {
        let date = DateFormatter.date(
            string: "2025-03-15 10:00:00",
            format: .mediumDateMediumTime,
            timeZone: .gmt8
        )!
        let value = MarriottDate(instant: date)
        #expect(value.kind == .instant)
        #expect(value.asInstant() == date)
    }

    @Test
    func initZoned() throws {
        let day = try LocalDate(year: 2025, month: 3, day: 15)
        let value = try MarriottDate(
            zoned: day.year,
            month: day.month,
            day: day.day,
            hour: 14,
            minute: 30,
            second: 5,
            timeZone: .gmt8
        )
        #expect(value.kind == .zonedLocalDateTime)
        #expect(value.hour == 14)
        #expect(value.minute == 30)
        #expect(value.second == 5)
        #expect(value.timeZone == .gmt8)
    }

    // MARK: - Properties

    @Test
    func propertiesCalendarDay() throws {
        let value = try stay()
        #expect(value.kind == .calendarDay)
        #expect(value.hour == nil)
        #expect(value.minute == nil)
        #expect(value.second == nil)
        #expect(value.timeZone == nil)
    }

    @Test
    func propertiesInstant() throws {
        let value = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        #expect(value.kind == .instant)
        #expect(value.calendarDayComponents() == nil)
        #expect(value.hour == nil)
        #expect(value.timeZone == nil)
    }

    @Test
    func propertiesZoned() throws {
        let value = try MarriottDate(
            wire: "2025-03-15 14:30:00",
            as: .naiveDateTime(timeZone: .gmt8)
        )
        #expect(value.day == 15)
        #expect(value.hour == 14)
        #expect(value.timeZone == .gmt8)
    }

    // MARK: - calendarDayComponents / asInstant / dateComponents (off-by-one)

    @Test
    func calendarDayComponentsInstantDependsOnTimeZone() throws {
        let instant = try MarriottDate(wire: "2025-03-15T02:00:00+08:00", as: .isoInstant)
        // 2025-03-15 02:00 +08 = 2025-03-14 18:00 UTC
        let asGMT8 = instant.calendarDayComponents(calendarDayTimeZone: .gmt8)
        let asUTC = instant.calendarDayComponents(calendarDayTimeZone: .utc)
        #expect(asGMT8?.day == 15)
        #expect(asUTC?.day == 14)
    }

    @Test
    func calendarDayComponentsCalendarDayIgnoresTimeZoneParameter() throws {
        let value = try stay()
        #expect(value.calendarDayComponents(calendarDayTimeZone: .gmt8) == (2025, 3, 15))
        #expect(value.calendarDayComponents(calendarDayTimeZone: .utc) == (2025, 3, 15))
    }

    @Test
    func asInstantCalendarDayUsesGMTMidnight() throws {
        let value = try stay()
        let instant = value.asInstant()!
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = .gmt
        let parts = calendar.dateComponents([.year, .month, .day, .hour], from: instant)
        #expect(parts.year == 2025)
        #expect(parts.month == 3)
        #expect(parts.day == 15)
        #expect(parts.hour == 0)
    }

    @Test
    func dateComponentsInstantUsesCalendarDayTimeZone() throws {
        let instant = try MarriottDate(wire: "2025-03-15T02:00:00+08:00", as: .isoInstant)
        let gmt8 = instant.dateComponents(calendarDayTimeZone: .gmt8)
        let utc = instant.dateComponents(calendarDayTimeZone: .utc)
        #expect(gmt8.day == 15)
        #expect(utc.day == 14)
    }

    @Test
    func dateComponentsZonedOmitsZoneInComponents() throws {
        let day = try LocalDate(year: 2025, month: 3, day: 15)
        let zoned = try MarriottDate(
            zoned: day.year,
            month: day.month,
            day: day.day,
            hour: 9,
            minute: 0,
            second: 0,
            timeZone: .gmt8
        )
        let parts = zoned.dateComponents()
        #expect(parts.year == 2025)
        #expect(parts.hour == 9)
    }

    // MARK: - formatted (UI)

    @Test
    func formattedChinesePresets() throws {
        let value = try stay()
        #expect(try value.formatted(.chineseMonthDay) == "3月15日")
        #expect(try value.formatted(.chineseMonthDayWeekday) == "3月15日，星期六")
        #expect(try value.formatted(.chineseYearMonthDay) == "2025年3月15日")
    }

    @Test
    func formattedLocaleSensitivePresetsZhCN() throws {
        let value = try stay()
        #expect(try value.formatted(.monthDayNumeric) == "3/15")
        #expect(try value.formatted(.yearMonth) == "2025/3")
        #expect(try value.formatted(.yearMonthDayAbbreviated) == "2025年3月15日")
        #expect(try value.formatted(.monthWideYear) == "2025年3月")
        #expect(try value.formatted(.longDate) == "2025年3月15日")
        #expect(try value.formatted(.shortDate) == "2025/3/15")
    }

    @Test
    func formattedInstantChineseUsesGmt8CalendarDay() throws {
        let instant = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        #expect(try instant.formatted(.chineseMonthDay) == "3月15日")
    }

    @Test
    func formattedInstantLocaleUIUsesAsLocalDateInGmt8() throws {
        // +08 10:00 on Mar 15 → still Mar 15 in gmt8 for calendar day UI
        let instant = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        #expect(try instant.formatted(.monthDayNumeric) == "3/15")
        // 2025-03-15 00:30 UTC → Mar 15 morning in +08, still 15th in gmt8
        let earlyUTC = try MarriottDate(wire: "2025-03-15T00:30:00+00:00", as: .isoInstant)
        #expect(try earlyUTC.formatted(.monthDayNumeric) == "3/15")
    }

    @Test
    func formattedInstantLocaleUIShiftsWithDefaultGmt8CalendarDay() throws {
        // 2025-03-14 20:00 UTC → Mar 15 04:00 in gmt8 → UI month/day uses gmt8 local date
        let instant = try MarriottDate(wire: "2025-03-14T20:00:00+00:00", as: .isoInstant)
        #expect(try instant.formatted(.monthDayNumeric) == "3/15")
        #expect(instant.calendarDayComponents(calendarDayTimeZone: .utc)?.day == 14)
    }

    // MARK: - formatted (wire)

    @Test
    func formattedCustomWireCalendarDay() throws {
        let value = try stay()
        #expect(try value.formatted(.custom(.medium(.hyphen)), timeZone: .gmt) == "2025-03-15")
        #expect(try value.formatted(.custom(.medium(.slash))) == "2025/03/15")
    }

    @Test
    func formattedCustomWireInstantCrossesCalendarDayInGmt8() throws {
        let boundary = DateFormatter.date(
            string: "2025-03-15 18:00:00",
            format: .mediumDateMediumTime,
            timeZone: .utc
        )!
        let value = MarriottDate(instant: boundary)
        #expect(try value.formatted(.custom(.medium(.slash)), timeZone: .gmt8) == "2025/03/16")
        #expect(try value.formatted(.custom(.medium(.slash)), timeZone: .utc) == "2025/03/15")
    }

    @Test
    func formattedCustomWireZonedUsesWallClockForFullDateTime() throws {
        let day = try LocalDate(year: 2025, month: 3, day: 15)
        let zoned = try MarriottDate(
            zoned: day.year,
            month: day.month,
            day: day.day,
            hour: 23,
            minute: 0,
            second: 0,
            timeZone: .gmt8
        )
        let wire = try zoned.formatted(.custom(.mediumDateMediumTime), timeZone: .gmt8)
        #expect(wire.contains("2025-03-15"))
        #expect(wire.contains("23:00:00"))
    }

    // MARK: - Math

    @Test
    func addingDaysCalendarAndZoned() throws {
        let value = try stay()
        let next = value.adding(days: 1)
        #expect(next?.day == 16)

        let zoned = try MarriottDate(
            wire: "2025-03-15 10:00:00",
            as: .naiveDateTime(timeZone: .gmt8)
        )
        let zonedNext = zoned.adding(days: 1)
        #expect(zonedNext?.day == 16)
        #expect(zonedNext?.hour == 10)
    }

    @Test
    func addingDaysInstantReturnsNil() throws {
        let instant = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        #expect(instant.adding(days: 1) == nil)
    }

    @Test
    func daysSinceBetweenCalendarDays() throws {
        let start = try stay()
        let end = try MarriottDate(wire: "2025-03-20", as: .yyyyMMdd)
        #expect(start.days(since: end) == -5)
        #expect(end.days(since: start) == 5)
    }

    @Test
    func daysSinceWithInstantReturnsNil() throws {
        let stay = try stay()
        let instant = try MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        #expect(stay.days(since: instant) == nil)
    }

    // MARK: - Hashable

    @Test
    func hashableCalendarDay() throws {
        let a = try stay()
        let b = try MarriottDate(wire: "2025-03-15", as: .yyyyMMdd)
        #expect(a == b)
    }

    // MARK: - Western default TZ / off-by-one regression

    @Test
    func calendarDayUIStableWhenDefaultTimeZoneIsWestern() throws {
        try withWesternDefaultTimeZone {
            let stay = try stay()
            let day = try LocalDate(year: 2025, month: 3, day: 15)
            let zoned = try MarriottDate(
                zoned: day.year,
                month: day.month,
                day: day.day,
                hour: 12,
                minute: 0,
                second: 0,
                timeZone: .gmt8
            )

            #expect(try stay.formatted(.monthDayNumeric) == "3/15")
            #expect(try stay.formatted(.chineseYearMonthDay) == "2025年3月15日")
            #expect(try zoned.formatted(.monthDayNumeric) == "3/15")

            let gmtMidnight = day.startDate(in: .gmt)
            let western = TimeZone(identifier: "America/Los_Angeles")!
            let formatter = DateFormatter()
            formatter.locale = Locale(identifier: "en_US")
            formatter.timeZone = western
            formatter.setLocalizedDateFormatFromTemplate("Md")
            let numericFromDate = formatter.string(from: gmtMidnight)
            #expect(numericFromDate == "3/14")

            let stayMonthDay = try stay.formatted(.monthDayNumeric)
            #expect(stayMonthDay == "3/15")
            #expect(numericFromDate != stayMonthDay)
        }
    }

    @Test
    func localDateWireDisplayNotAffectedByDeviceTimeZoneWhenUsingGmtAnchor() throws {
        try withWesternDefaultTimeZone {
            let stay = try stay()
            #expect(try stay.formatted(.custom(.medium(.hyphen))) == "2025-03-15")
        }
    }

    // MARK: - Helpers

    private func expectUnparseable(
        wire: String,
        profile: MarriottDateParseProfile,
        sourceLocation: SourceLocation = #_sourceLocation
    ) {
        do {
            _ = try MarriottDate(wire: wire, as: profile)
            Issue.record("Expected unparseable", sourceLocation: sourceLocation)
        } catch let error as MarriottDateError {
            #expect(error == .unparseable(wire), sourceLocation: sourceLocation)
        } catch {
            Issue.record("Unexpected error: \(error)", sourceLocation: sourceLocation)
        }
    }

    private func expectMissingTimeZone(
        wire: String,
        sourceLocation: SourceLocation = #_sourceLocation
    ) {
        do {
            _ = try MarriottDate(wire: wire, as: .auto())
            Issue.record("Expected missingTimeZoneForNaiveDateTime", sourceLocation: sourceLocation)
        } catch let error as MarriottDateError {
            #expect(error == .missingTimeZoneForNaiveDateTime(wire), sourceLocation: sourceLocation)
        } catch {
            Issue.record("Unexpected error: \(error)", sourceLocation: sourceLocation)
        }
    }

}

// Fix empty-wire unparseable expectation: init keeps original wire in error for empty trim case
extension MarriottDateTests {
    @Test
    func initWireEmptyThrowsOriginalWire() {
        do {
            _ = try MarriottDate(wire: "", as: .yyyyMMdd)
            Issue.record("Expected throw")
        } catch let error as MarriottDateError {
            #expect(error == .unparseable(""))
        } catch {
            Issue.record("Unexpected error")
        }
    }
}
