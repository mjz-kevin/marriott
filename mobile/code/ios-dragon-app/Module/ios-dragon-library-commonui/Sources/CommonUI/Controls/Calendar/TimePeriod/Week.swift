//
//  Week.swift
//  CommonUI
//
//  Created by Paul Kim on 3/3/25.
//

import Foundation

extension Calendar {
    
    public struct Week: TimePeriod, DayCollection {
        
        /// Date components representing this week.
        public var dateComponents: DateComponents {
            calendar.dateComponents([.year, .month, .weekOfYear, .weekOfMonth], from: startDate)
        }
        
        public static var calendarComponent: Calendar.Component { .weekOfYear }
        
        public static func periodAnchorComponents(calendar: Calendar) -> DateComponents {
            let minimumWeekday = calendar.minimumRange(of: .weekday)?.lowerBound
            return DateComponents(calendar: calendar, weekday: minimumWeekday)
        }
        
        public let calendar: Calendar
        public let dateRange: Range<Date>
        public let dayOfWeekIndices: [DayOfWeekIndex]
        
        /// Errors that can occur when working with a Week.
        public enum WeekError: Error {
            /// The provided day of week index is invalid for this week
            case invalidDayOfWeekIndex
        }

        /// Creates a week containing the specified reference date.
        ///
        /// - Parameters:
        ///   - refDate: A date that should be contained within the week.
        ///   - calendar: The calendar to use for calculations. Defaults to the current user's calendar.
        /// - Throws: An error if the week cannot be created from the provided date.
        public init(containing refDate: Date, calendar: Calendar = .current) throws {
            guard let dayOfWeekIndexRange = calendar.range(of: .weekday, in: .weekOfMonth, for: refDate) else {
                throw DateComponentsError.invalidComponentRange
            }
            
            // Get the start of the week containing refDate
            let dayOfWeekOfRefDate = calendar.component(.weekday, from: refDate)
            let daysToSubtract = (dayOfWeekOfRefDate - calendar.firstWeekday + dayOfWeekIndexRange.count) % dayOfWeekIndexRange.count
            
            guard let startDate = calendar.date(byAdding: .day, value: -daysToSubtract, to: refDate),
                  let endDate = calendar.date(byAdding: .month, value: 1, to: startDate) else {
                throw DateComponentsError.invalidDateComponents
            }
            
            self.calendar = calendar
            self.dateRange = startDate..<endDate
            self.dayOfWeekIndices = Array(dayOfWeekIndexRange)
        }
        
        /// Returns the localized month symbol for the month containing this week.
        ///
        /// - Parameters:
        ///   - locale: The locale to use for localization. Defaults to the user's current locale.
        ///   - usage: The usage context for the symbol. Defaults to `.standalone`.
        ///   - style: The formatting style to use for the symbol. Defaults to `.full`.
        /// - Returns: A string containing the localized month symbol.
        /// - Throws: An error if the month symbol cannot be retrieved.
        func monthSymbol(
            locale: Locale = .current,
            usage: Calendar.SymbolUsage = .standalone,
            style: Calendar.SymbolStyle = .full
        ) throws -> String {
            let month = calendar.component(.month, from: startDate)
            return try calendar.monthSymbol(for: month, usage: usage, style: style)
        }
        
        /// Returns a day within this week at the specified day of week position.
        ///
        /// - Parameter dayOfWeek: The day of week index.
        /// - Returns: A day object at the specified position.
        /// - Throws: `WeekError.invalidDayOfWeekIndex` if the day of week index is invalid.
        /// - Throws: An error if a day cannot be matched with the provided index.
        func day(dayOfWeek: DayOfWeekIndex) throws -> Day {
            guard dayOfWeekIndices.contains(dayOfWeek) else {
                throw WeekError.invalidDayOfWeekIndex
            }
            
            var dateComponents = self.dateComponents
            dateComponents.weekday = dayOfWeek
            
            return try day(matching: dateComponents)
        }
        
    }
}

extension Calendar.Week: CustomStringConvertible {
    
    public var description: String {
        let formatter = DateFormatter()
        formatter.calendar = calendar
        formatter.locale = calendar.locale ?? Locale.current
        formatter.timeZone = calendar.timeZone
//        formatter.dateFormat = "EEE MM/dd/yy"
        formatter.dateStyle = .short
        return formatter.string(from: startDate)
    }
    
}


// MARK: - Factory methods

extension Calendar {
    
    /// Returns the current week.
    ///
    /// - Returns: The week containing the current date.
    /// - Throws: An error if the week cannot be created.
    func currentWeek() throws -> Week {
        return try week(containing: .now)
    }
    
    /// Returns a week containing the specified date.
    ///
    /// - Parameter date: The date that should be contained within the week.
    /// - Returns: A week containing the specified date.
    /// - Throws: An error if the week cannot be created.
    func week(containing date: Date) throws -> Week {
        return try timePeriod(containing: date)
    }
    
    /// Returns all weeks that intersect with the given date range.
    ///
    /// - Parameter dateRange: The date range to find intersecting weeks for.
    /// - Returns: An array of weeks that intersect with the date range.
    /// - Throws: An error if the weeks cannot be created.
    func weeks(intersecting dateRange: Range<Date>) throws -> [Week] {
        return try timePeriods(intersecting: dateRange)
    }
    
    /// Returns all weeks that intersect with the given closed date range.
    ///
    /// - Parameter dateRange: The closed date range to find intersecting weeks for.
    /// - Returns: An array of weeks that intersect with the date range.
    /// - Throws: An error if the weeks cannot be created.
    func weeks(intersecting dateRange: ClosedRange<Date>) throws -> [Week] {
        return try timePeriods(intersecting: dateRange)
    }
    
    /// Returns a week containing the specified day.
    ///
    /// - Parameter day: The day that should be contained within the week.
    /// - Returns: A week containing the specified day.
    /// - Throws: An error if the week cannot be created.
    func week(containing day: Day) throws -> Week {
        return try timePeriod(containing: day)
    }
    
    /// Returns all weeks that intersect with the given range of days.
    ///
    /// - Parameter range: The range of days to find intersecting weeks for.
    /// - Returns: An array of weeks that intersect with the day range.
    /// - Throws: An error if the weeks cannot be created.
    func weeks(intersecting range: Range<Day>) throws -> [Week] {
        return try timePeriods(intersecting: range)
    }
    
    /// Returns all weeks that intersect with the given closed range of days.
    ///
    /// - Parameter range: The closed range of days to find intersecting weeks for.
    /// - Returns: An array of weeks that intersect with the day range.
    /// - Throws: An error if the weeks cannot be created.
    func weeks(intersecting range: ClosedRange<Day>) throws -> [Week] {
        return try timePeriods(intersecting: range)
    }
    
}


