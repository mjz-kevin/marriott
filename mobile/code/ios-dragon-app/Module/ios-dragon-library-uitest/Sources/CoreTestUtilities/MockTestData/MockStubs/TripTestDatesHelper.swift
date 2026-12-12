//
//  TripTestDates.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/14/25.
//

import Foundation

public enum TripTestDates {
    case current
    case yesterday
    case pastWeek
    case pastMonth
    case tomorrow
    case nextWeek
    case specifiedDate(Date)
    case dateRange(start: Date, end: Date)

    var timezone: TimeZone {
        return TimeZone(identifier: "America/Los_Angeles") ?? TimeZone.current
    }

    var calendar: Calendar {
        var current = Calendar.current
        current.timeZone = timezone
        return current
        
    }
    
    public static func from(year: Int, month: Int, day: Int, duration: Int = 3) -> TripTestDates {
        let calendar = Calendar.current
        let startDate = calendar.date(from: DateComponents(year: year, month: month, day: day))!
        let endDate = calendar.date(byAdding: .day, value: duration, to: startDate)!
        return .dateRange(start: startDate, end: endDate)
        
    }

    public func startDate() -> Date {

        let baseDate: Date
        switch self {
        case .current:
            baseDate = Date()
        case .yesterday:
            baseDate = Date().addingTimeInterval(-86400)
        case .pastWeek:
            baseDate = Date().addingTimeInterval(-86400 * 7)
        case .pastMonth:
            baseDate = Date().addingTimeInterval(-86400 * 7 * 4)
        case .tomorrow:
            baseDate = Date().addingTimeInterval(86400)
        case .nextWeek:
            baseDate = Date().addingTimeInterval(86400 * 7)
        case .specifiedDate(let date):
            baseDate = date
        case .dateRange(let start, _):
            baseDate = start
        }

        return calendar.startOfDay(for: baseDate)
    }

    public func endDate(duration: TimeInterval = 86400) -> Date {
        let baseEndDate: Date
        switch self {
        case .current, .yesterday, .pastWeek, .pastMonth, .tomorrow, .nextWeek,
            .specifiedDate:
            baseEndDate = startDate().addingTimeInterval(duration)
        case .dateRange(_, let end):
            baseEndDate = end
        }

        return calendar.startOfDay(for: baseEndDate)
    }

    public func startDateFormat(_ format: String) -> String {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = format

        return dateFormatter.string(from: startDate())
    }

    public func endDateFormat(_ format: String, duration: TimeInterval)
        -> String
    {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = format
        return dateFormatter.string(from: endDate(duration: duration))
    }

    public func dateRangeFormat(
        _ startFormat: String = "MMM d",
        _ endFormat: String = "d",
        duration: TimeInterval = 86400,
        separator: String = " - "
    ) -> String {
        let calendar = Calendar.current
        let startMonth = calendar.component(.month, from: startDate())
        let endMonth = calendar.component(
            .month,
            from: endDate(duration: duration)
        )

        if startMonth != endMonth {
            return startDateFormat(startFormat) + separator
                + endDateFormat(startFormat, duration: duration)
        } else {
            return startDateFormat(startFormat) + separator
                + endDateFormat(endFormat, duration: duration)
        }
    }
}
