//
//  Day.swift
//  CommonUI
//
//  Created by Paul Kim on 3/3/25.
//

import Foundation

extension Calendar {
    
    public struct Day: Calendar.TimePeriod {
        
        /// Date components representing this day.
        public var dateComponents: DateComponents {
            calendar.dateComponents([.year, .month, .day], from: startDate)
        }
        
        public static var calendarComponent: Calendar.Component { .day }
        
        public static func periodAnchorComponents(calendar: Calendar) -> DateComponents {
            let minimumHour = calendar.minimumRange(of: .hour)?.lowerBound
            return DateComponents(calendar: calendar, hour: minimumHour)
        }
        
        public let calendar: Calendar
        public let dateRange: Range<Date>
        
        /// Creates a day containing the specified reference date.
        ///
        /// - Parameters:
        ///   - refDate: A date that should be contained within the day.
        ///   - calendar: The calendar to use for calculations. Defaults to the current user's calendar.
        /// - Throws: `DateComponentsError.invalidDateComponents` if the day's start or end date cannot be computed.
        public init(containing refDate: Date, calendar: Calendar = .current) throws {
            let startDate = calendar.startOfDay(for: refDate)
            guard let endDate = calendar.date(byAdding: .day, value: 1, to: startDate) else {
                throw DateComponentsError.invalidDateComponents
            }
            
            self.calendar = calendar
            self.dateRange = startDate..<endDate
        }
        
        /// The day of week component (e.g., 1 = Sunday in Gregorian calendar with firstWeekday = 1).
        public var dayOfWeekComponent: Int {
            calendar.component(.weekday, from: startDate)
        }
        
        /// The month component of this day (e.g., 1 = January in Gregorian calendar).
        public var monthComponent: Int {
            calendar.component(.month, from: startDate)
        }
        
        /// The day of month component (e.g., 1-31 in Gregorian calendar).
        public var dayComponent: Int {
            calendar.component(.day, from: startDate)
        }
        
        /// The year component of this day.
        public var yearComponent: Int {
            calendar.component(.year, from: startDate)
        }
        
        /// Returns a formatted date string for this day.
        ///
        /// - Parameters:
        ///   - locale: The locale to use for formatting. Defaults to the user's current locale.
        ///   - dateStyle: The style to use for the date. Defaults to `.complete`.
        ///   - capitalizationContext: The capitalization context for formatting. Defaults to `.standalone`.
        /// - Returns: A formatted date string.
        func formattedDate(
            locale: Locale = .current,
            style dateStyle: Date.FormatStyle.DateStyle = .complete,
            capitalizationContext: FormatStyleCapitalizationContext = .standalone
        ) -> String {
            let formatStyle = Date.FormatStyle(
                date: dateStyle,
                locale: locale,
                calendar: calendar,
                timeZone: calendar.timeZone,
                capitalizationContext: capitalizationContext
            )

            return startDate.formatted(formatStyle)
        }
        
        /// Returns the localized day of week symbol for this day.
        ///
        /// - Parameters:
        ///   - locale: The locale to use for localization. Defaults to the user's current locale.
        ///   - usage: The usage context for the symbol. Defaults to `.standalone`.
        ///   - style: The formatting style to use for the symbol. Defaults to `.full`.
        /// - Returns: A string containing the localized month symbol.
        /// - Throws: An error if the day of week symbol cannot be retrieved.
        func dayOfWeekSymbol(
            locale: Locale = .current,
            usage: Calendar.SymbolUsage = .standalone,
            style: Calendar.SymbolStyle = .full
        ) throws -> String {
            let dayOfWeek = calendar.component(.weekday, from: startDate)
            return try calendar.dayOfWeekSymbol(
                for: dayOfWeek,
                locale: locale,
                usage: usage,
                style: style
            )
        }
        
        /// Returns the localized month symbol for the month containing this day.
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
            return try calendar.monthSymbol(
                for: month,
                locale: locale,
                usage: usage,
                style: style
            )
        }

    }
    
}


extension Calendar.Day: CustomStringConvertible {
    
    public var description: String {
        let formatter = DateFormatter()
        formatter.calendar = calendar
        formatter.locale = calendar.locale ?? Locale.current
        formatter.timeZone = calendar.timeZone
        formatter.dateStyle = .short
        return formatter.string(from: startDate)
    }
    
}


// MARK: - Factory methods

public extension Calendar {
    
    /// Returns a day containing the specified date.
    ///
    /// - Parameters:
    ///   - date: The date that should be contained within the day.
    ///   - locale: The locale to use for the day. Defaults to the user's current locale.
    /// - Returns: A day containing the specified date.
    /// - Throws: An error if the day cannot be created.
    func day(containing date: Date, locale: Locale = .current) throws -> Day {
        return try timePeriod(containing: date)
    }
    
    /// Returns the current day.
    ///
    /// - Returns: The day containing the current date.
    /// - Throws: An error if the day cannot be created.
    func currentDay() throws -> Day {
        return try day(containing: .now)
    }
    /// Returns all days that intersect with the given date range.
    ///
    /// - Parameter dateRange: The date range to find intersecting days for.
    /// - Returns: An array of days that intersect with the date range.
    /// - Throws: An error if the days cannot be created.
    func days(intersecting dateRange: Range<Date>) throws -> [Day] {
        return try timePeriods(intersecting: dateRange)
    }
    
    /// Returns all days that intersect with the given closed date range.
    ///
    /// - Parameter dateRange: The closed date range to find intersecting days for.
    /// - Returns: An array of days that intersect with the date range.
    /// - Throws: An error if the days cannot be created.
    func days(intersecting dateRange: ClosedRange<Date>) throws -> [Day] {
        return try timePeriods(intersecting: dateRange)
    }

}

