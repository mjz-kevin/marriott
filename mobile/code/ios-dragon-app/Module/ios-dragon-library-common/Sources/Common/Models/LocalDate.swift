//
//  LocalDate.swift
//  Common
//

import Foundation

/// A calendar date (year / month / day) without time or timezone.
///
/// Use for wire values such as `yyyy-MM-dd` and stay dates. For an exact moment in time, use `Date`.
///
/// Converting to `Date` via ``startDate(in:)`` / ``asDate(in:)`` defaults to `.gmt` so the calendar
/// components are not reinterpreted in the device time zone (which can shift the day west of GMT).
/// Pass an explicit `timeZone` when you need local-midnight semantics (e.g. hotel property zone).
public struct LocalDate: Sendable, Codable, Hashable, Comparable {

    public enum ParseError: Error, Equatable {
        case invalidFormat(String)
        case invalidDateString(String)
        case invalidDateComponents(DateComponents)
    }

    public let year: Int
    public let month: Int
    public let day: Int

    public init(year: Int, month: Int, day: Int) throws {
        var components = DateComponents()
        components.year = year
        components.month = month
        components.day = day

        guard Calendar.shared.gregorianGMT.date(from: components) != nil else {
            throw ParseError.invalidDateComponents(
                DateComponents(year: year, month: month, day: day)
            )
        }

        self.year = year
        self.month = month
        self.day = day
    }

    /// Extracts the calendar date of `date` in `timeZone`.
    public init(from date: Date, timeZone: TimeZone = .current) {
        var calendar = Calendar.shared.gregorian
        calendar.timeZone = timeZone
        let components = calendar.dateComponents([.year, .month, .day], from: date)
        self.year = components.year!
        self.month = components.month!
        self.day = components.day!
    }

    public static func today(in timeZone: TimeZone = .current) -> LocalDate {
        LocalDate(from: .now, timeZone: timeZone)
    }

}

// MARK: - Conversion

public extension LocalDate {

    func asDate(in timeZone: TimeZone = .gmt) -> Date {
        startDate(in: timeZone)
    }

    func startDate(in timeZone: TimeZone = .gmt) -> Date {
        dateRange(in: timeZone).lowerBound
    }

    func endDate(in timeZone: TimeZone = .gmt) -> Date {
        dateRange(in: timeZone).upperBound.addingTimeInterval(-1)
    }

    func contains(_ date: Date, in timeZone: TimeZone = .gmt) -> Bool {
        dateRange(in: timeZone).contains(date)
    }

    func adding(days: Int) -> LocalDate {
        let added = Calendar.shared.gregorianGMT.date(
            byAdding: .day,
            value: days,
            to: startDate(in: .gmt)
        )!
        return LocalDate(from: added, timeZone: .gmt)
    }

    func days(since other: LocalDate) -> Int {
        let dayComponents = Calendar.shared.gregorianGMT.dateComponents(
            [.day],
            from: other.startDate(in: .gmt),
            to: startDate(in: .gmt)
        )
        return dayComponents.day!
    }

    func days(until other: LocalDate) -> Int {
        other.days(since: self)
    }

    public static func < (lhs: LocalDate, rhs: LocalDate) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        if lhs.month != rhs.month { return lhs.month < rhs.month }
        return lhs.day < rhs.day
    }

    private func dateRange(in timeZone: TimeZone) -> Range<Date> {
        let calendar = Calendar.gregorian(in: timeZone)
        var components = DateComponents()
        components.year = year
        components.month = month
        components.day = day
        components.timeZone = timeZone
        let startDate = calendar.date(from: components)!
        let endDate = calendar.date(byAdding: .day, value: 1, to: startDate)!
        return startDate..<endDate
    }
}

public extension Range where Bound == LocalDate {

    func contains(_ date: Date, in timeZone: TimeZone = .gmt) -> Bool {
        let lowerDate = lowerBound.startDate(in: timeZone)
        let upperDate = upperBound.startDate(in: timeZone)
        return date >= lowerDate && date < upperDate
    }

    func contains(_ localDate: LocalDate) -> Bool {
        localDate >= lowerBound && localDate < upperBound
    }
}

public extension ClosedRange where Bound == LocalDate {

    func contains(_ date: Date, in timeZone: TimeZone) -> Bool {
        let lowerDate = lowerBound.startDate(in: timeZone)
        let upperDate = upperBound.endDate(in: timeZone)
        return date >= lowerDate && date < upperDate
    }

    func contains(_ localDate: LocalDate) -> Bool {
        localDate >= lowerBound && localDate <= upperBound
    }
}
