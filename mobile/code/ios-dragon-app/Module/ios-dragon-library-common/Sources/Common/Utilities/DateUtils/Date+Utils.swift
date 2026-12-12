//
//  Date+Utils.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

/// Represents different calendar time boundaries for date calculations.
public enum CalendarBoundary {
    case hour
    case halfHour
    case quarterHour
    case day(inTimeZone: TimeZone)
}

extension Date {

    /// Returns the next occurrence of the specified calendar boundary.
    /// - Parameters:
    ///   - boundary: The calendar boundary to find (e.g., hour, halfHour, quarterHour, day)
    ///   - calendar: The calendar to use for calculations (defaults to .current)
    /// - Returns: A date representing the next occurrence of the boundary
    public func nextBoundary(_ boundary: CalendarBoundary, calendar: Calendar = .current) -> Date {
        switch boundary {
        case .hour:
            return calendar.nextDate(
                after: self,
                matching: DateComponents(minute: 0, second: 0),
                matchingPolicy: .nextTime
            ) ?? self

        case .halfHour:
            let components = calendar.dateComponents([.hour, .minute], from: self)
            let targetMinute = (components.minute ?? 0) < 30 ? 30 : 0
            let nextComponents = DateComponents(minute: targetMinute, second: 0)

            return calendar.nextDate(
                after: self,
                matching: nextComponents,
                matchingPolicy: .nextTime
            ) ?? self

        case .quarterHour:
            let components = calendar.dateComponents([.hour, .minute], from: self)
            let currentMinute = components.minute ?? 0

            let targetMinute: Int
            if currentMinute < 15 {
                targetMinute = 15
            } else if currentMinute < 30 {
                targetMinute = 30
            } else if currentMinute < 45 {
                targetMinute = 45
            } else {
                targetMinute = 0
            }

            let nextComponents = DateComponents(minute: targetMinute, second: 0)

            return calendar.nextDate(
                after: self,
                matching: nextComponents,
                matchingPolicy: .nextTime
            ) ?? self

        case .day(let timeZone):
            var dayCalendar = Calendar.current
            dayCalendar.timeZone = timeZone
            return dayCalendar.nextDate(
                after: self,
                matching: DateComponents(hour: 0, minute: 0, second: 0),
                matchingPolicy: .nextTime
            ) ?? self
        }
    }
    
    /// Returns a string representation of this Date formatted as an ISO 8601 date-time using system local time zone.
    /// For example, Oct. 28 2020 at 9:08:32.301 am PST is returned as `2020-10-28`
    /// - Returns: a string representation of the given Date formatted as an ISO 8601 date-time using system local time zone.
    public func getISO8601FullDate() -> String {
        getISO8601Date(for: .withFullDate, needTime: false)
    }
    
    /// Returns a string representation of this Date formatted as an ISO 8601 date-time using system local time zone.
    /// For example, Oct. 28 2020 at 9:08:32.301 am PST is returned as `2020-10-28T09:08:32-08:00`
    /// - Returns: a string representation of the given Date formatted as an ISO 8601 date-time using system local time zone.
    public func getISO8601DateTime() -> String {
        getISO8601Date(for: .withFullDate)
    }
    
    public func getISO8601Date(for option: ISO8601DateFormatter.Options, needTime: Bool = true) -> String {
        let formatter = ISO8601DateFormatter()
        formatter.timeZone = TimeZone.current
        formatter.formatOptions.remove(.withTimeZone)
        if !needTime {
            formatter.formatOptions.remove(.withTime)
        }
        formatter.formatOptions.insert(option)
        return formatter.string(from: self)
    }
}

extension Calendar {

    /// Returns the next occurrence of the specified calendar boundary after a given date.
    /// Uses the calendar's configured timezone for calculations.
    /// - Parameters:
    ///   - boundary: The calendar boundary to find (e.g., hour, halfHour, quarterHour, day)
    ///   - date: The date after which to find the next boundary
    /// - Returns: A date representing the next occurrence of the boundary
    public func nextBoundary(_ boundary: CalendarBoundary, after date: Date) -> Date {
        date.nextBoundary(boundary, calendar: self)
    }
}

public extension Date {
    
    /// Calculate how many days between two dates.
    ///
    /// - Parameters:
    ///   - start: The start date
    ///   - end: The end date
    ///   - calendar: The current calendar
    /// - Returns: The amount of how many days
    static func daysBetweenDates(start: Date, end: Date, calendar: Calendar = Calendar.current) -> Int? {
        calendar.dateComponents([.day], from: start, to: end).day
    }
    
    var startOfDay: Date {
       Calendar.current.startOfDay(for: self)
    }
    
    func isBetween(begin: Date, end: Date) -> Bool {
        self >= begin && self <= end
    }

    /// Whether an expiration date falls within `[referenceDate, referenceDate + withinDays]` (inclusive, start-of-day).
    ///
    /// - Parameters:
    ///   - expirationDate: The item's expiration date.
    ///   - withinDays: Number of days from `referenceDate` that still count as expiring soon.
    ///   - referenceDate: Anchor date, typically today (defaults to now).
    ///   - calendar: Calendar used for day boundaries.
    /// - Returns: `true` when expiration is today or later and not later than `withinDays` after reference.
    static func isExpiringWithin(
        expirationDate: Date,
        days withinDays: Int,
        referenceDate: Date = Date(),
        calendar: Calendar = .current
    ) -> Bool {
        guard withinDays >= 0 else { return false }

        let referenceDay = calendar.startOfDay(for: referenceDate)
        let expirationDay = calendar.startOfDay(for: expirationDate)
        guard expirationDay >= referenceDay else { return false }

        let threshold = referenceDay.adding(.day, value: withinDays, calendar: calendar)
        return expirationDay <= threshold
    }

    /// Instance helper when `self` is the expiration date.
    func isExpiringWithin(
        days withinDays: Int,
        referenceDate: Date = Date(),
        calendar: Calendar = .current
    ) -> Bool {
        Self.isExpiringWithin(
            expirationDate: self,
            days: withinDays,
            referenceDate: referenceDate,
            calendar: calendar
        )
    }
}
