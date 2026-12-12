//
//  Month.swift
//  CommonUI
//
//  Created by Paul Kim on 3/3/25.
//

import Foundation

extension Calendar {
    
    public struct Month: TimePeriod, DayCollection {
        
        /// Date components representing this month.
        public var dateComponents: DateComponents {
            calendar.dateComponents([.year, .month], from: startDate)
        }
        
        public enum MonthError: Error {
            /// The provided week of month index is invalid for this month
            case invalidWeekOfMonthIndex
            /// The provided day of week index is invalid
            case invalidDayOfWeekIndex
            /// The provided day of month index is invalid for this month
            case invalidDayOfMonthIndex
        }
        
        public static var calendarComponent: Calendar.Component { .month }
        
        public static func periodAnchorComponents(calendar: Calendar) -> DateComponents {
            let minimumDay = calendar.minimumRange(of: .day)?.lowerBound
            return DateComponents(calendar: calendar, day: minimumDay)
        }
        
        public let calendar: Calendar
        public let dateRange: Range<Date>
        
        /// All week indices within this month.
        public let weekOfMonthIndices: [WeekOfMonthIndex]
        
        /// All day of week indices applicable to this month.
        public let dayOfWeekIndices: [DayOfWeekIndex]
        
        /// All day of month indices for this month.
        public let dayOfMonthIndices: [DayOfMonthIndex]
        
        /// The indices representing weekend days in this month.
        public var weekendIndices: [DayOfWeekIndex] = []
        
        /// The index of the first day of week that falls on a weekend.
        /// For example, if 6 is returned, it indicates that day of week index 6 (which typically
        /// corresponds to Saturday in calendars where firstWeekday is 1) is the first weekend day.
        var leadingWeekendDayOfWeekIndex: DayOfWeekIndex? {
            weekendIndices.first
        }
        
        /// The index of the last day in the month that falls on a weekend.
        /// For example, if 7 is returned, it indicates that day of week index 7 (which typically
        /// corresponds to Sunday in calendars where firstWeekday is 1) is the last weekend day.
        var trailingWeekendDayOfWeekIndex: DayOfWeekIndex? {
            weekendIndices.last
        }
        
        /// Creates a month containing the specified reference date.
        ///
        /// - Parameters:
        ///   - refDate: A date that should be contained within the month.
        ///   - calendar: The calendar to use for calculations. Defaults to the current user's calendar.
        /// - Throws: An error if the month cannot be created from the provided date.
        public init(
            containing refDate: Date,
            calendar: Calendar = .current
        ) throws {
            guard let daysOfMonthRange = calendar.range(of: .day, in: .month, for: refDate) else {
                throw DateComponentsError.invalidComponentRange
            }
            
            // Get the start date of the month using the first value in range of days in month
            var startDateComponents = calendar.dateComponents([.year, .month], from: refDate)
            startDateComponents.day = daysOfMonthRange.lowerBound
            startDateComponents.hour = 0
            
            guard let startDate = calendar.date(from: startDateComponents),
                  let endDate = calendar.date(byAdding: .month, value: 1, to: startDate) else {
                throw DateComponentsError.invalidDateComponents
            }
            
            // Get days for week
            guard let dayOfWeekIndexRange = calendar.range(of: .weekday, in: .weekOfMonth, for: startDate) else {
                throw DateComponentsError.invalidComponentRange
            }
            
            guard let dayOfMonthIndexRange = calendar.range(of: .day, in: .month, for: startDate) else {
                throw DateComponentsError.invalidComponentRange
            }
            
            self.calendar = calendar
            self.dateRange = startDate..<endDate
            self.dayOfWeekIndices = Array(dayOfWeekIndexRange)
            self.dayOfMonthIndices = Array(dayOfMonthIndexRange)
            
            let firstWeekday = calendar.component(.weekday, from: startDate)
            let leadingEmptyDays = firstWeekday - dayOfWeekIndexRange.lowerBound
            let cellCount = leadingEmptyDays + dayOfMonthIndexRange.count
            let weekCount = Int(ceil(Double(cellCount) / Double(dayOfWeekIndexRange.count)))
            self.weekOfMonthIndices = Array(0..<weekCount)
            self.weekendIndices = getWeekendIndices()
        }
        
        /// Returns the indices of weekend days for this month.
        ///
        /// - Returns: An array of day of week indices representing weekend days.
        private func getWeekendIndices() -> [DayOfWeekIndex] {
            // Get the first day of the week containing the reference date
            var components = calendar.dateComponents([.yearForWeekOfYear, .weekOfYear], from: startDate)
            components.weekday = calendar.firstWeekday
            
            guard let weekStartDate = calendar.date(from: components) else {
                return []
            }
            
            // Find which days of this specific week are weekends
            return dayOfWeekIndices.compactMap { dayOffset in
                guard let dayDate = calendar.date(byAdding: .day, value: dayOffset, to: weekStartDate) else {
                    return nil
                }
                
                let weekday = calendar.component(.weekday, from: dayDate)
                return calendar.isDateInWeekend(dayDate) ? weekday : nil
            }
        }
        
        /// Returns the localized month symbol for this month.
        ///
        /// - Parameters:
        ///   - locale: The locale to use for localization. Defaults to the user's current locale.
        ///   - usage: The usage context for the symbol. Defaults to `.standalone`.
        ///   - style: The formatting style to use for the symbol. Defaults to `.full`.
        /// - Returns: A string containing the localized month symbol.
        func monthSymbol(
            locale: Locale = .current,
            usage: Calendar.SymbolUsage = .standalone,
            style: Calendar.SymbolStyle = .full
        ) throws -> String {
            let month = calendar.component(.month, from: startDate)
            return try calendar.monthSymbol(for: month, locale: locale, usage: usage, style: style)
        }
        
        /// Returns a day within this month at the specified day of month.
        ///
        /// - Parameter dayOfMonth: The day of month index.
        /// - Returns: A day object at the specified position.
        /// - Throws: `MonthError.invalidDayOfMonthIndex` if the day of month index is invalid.
        /// - Throws: An error if a day cannot be matched with the provided index.
        func day(dayOfMonth: DayOfMonthIndex) throws -> Day {
            guard dayOfMonthIndices.contains(dayOfMonth) else {
                throw MonthError.invalidDayOfMonthIndex
            }
            var dateComponents = dateComponents
            dateComponents.day = dayOfMonth
            return try day(matching: dateComponents)
        }
        
        /// Returns a day within this month at the specified week of month and day of week position.
        ///
        /// - Parameters:
        ///   - weekOfMonth: The index of the week within the month.
        ///   - dayOfWeek: The day of week index.
        /// - Returns: A day object at the specified position.
        /// - Throws: `MonthError.invalidWeekOfMonthIndex` if the week index is invalid,
        ///           `MonthError.invalidDayOfWeekIndex` if the day of week index is invalid.
        /// - Throws: An error if a day cannot be matched with the provided indices.
        func day(weekOfMonth: WeekOfMonthIndex, dayOfWeek: DayOfWeekIndex) throws -> Day {
            guard weekOfMonthIndices.contains(weekOfMonth) else {
                throw MonthError.invalidWeekOfMonthIndex
            }
            
            guard dayOfWeekIndices.contains(dayOfWeek) else {
                throw MonthError.invalidDayOfWeekIndex
            }

            guard let firstDayOfMonth = dayOfMonthIndices.first,
                  let firstWeekday = try? day(dayOfMonth: firstDayOfMonth).dayOfWeekComponent,
                  let weekIndex = weekOfMonthIndices.firstIndex(of: weekOfMonth),
                  let firstDayOfWeek = dayOfWeekIndices.first else {
                throw DateComponentsError.invalidDateComponents
            }
            
            let leadingEmptyDays = firstWeekday - firstDayOfWeek
            let dayOfMonth = weekIndex * dayOfWeekIndices.count + dayOfWeek - leadingEmptyDays
            
            return try day(dayOfMonth: dayOfMonth)
        }

    }
    
}


// MARK: - Factory methods

public extension Calendar {
    
    /// Returns the current month.
    ///
    /// - Returns: The month containing the current date.
    /// - Throws: An error if the month cannot be created.
    func currentMonth() throws -> Month {
        return try month(containing: .now)
    }
    
    /// Returns a month containing the specified date.
    ///
    /// - Parameter date: The date that should be contained within the month.
    /// - Returns: A month containing the specified date.
    /// - Throws: An error if the month cannot be created.
    func month(containing date: Date) throws -> Month {
        return try timePeriod(containing: date)
    }
    
    /// Returns all months that intersect with the given date range.
    ///
    /// - Parameter range: The date range to find intersecting months for.
    /// - Returns: An array of months that intersect with the date range.
    /// - Throws: An error if the months cannot be created.
    func months(intersecting range: Range<Date>) throws -> [Month] {
        return try timePeriods(intersecting: range)
    }

    /// Returns all months that intersect with the given closed date range.
    ///
    /// - Parameter range: The closed date range to find intersecting months for.
    /// - Returns: An array of months that intersect with the date range.
    /// - Throws: An error if the months cannot be created.
    func months(intersecting range: ClosedRange<Date>) throws -> [Month] {
        return try timePeriods(intersecting: range)
    }
    
    /// Returns a month containing the specified day.
    ///
    /// - Parameter day: The day that should be contained within the month.
    /// - Returns: A month containing the specified day.
    /// - Throws: An error if the month cannot be created.
    func month(containing day: Day) throws -> Month {
        return try timePeriod(containing: day)
    }
    
    /// Returns all months that intersect with the given range of days.
    ///
    /// - Parameter range: The range of days to find intersecting months for.
    /// - Returns: An array of months that intersect with the day range.
    /// - Throws: An error if the months cannot be created.
    func months(intersecting range: Range<Day>) throws -> [Month] {
        return try timePeriods(intersecting: range)
    }
    
    /// Returns all months that intersect with the given closed range of days.
    ///
    /// - Parameter range: The closed range of days to find intersecting months for.
    /// - Returns: An array of months that intersect with the day range.
    /// - Throws: An error if the months cannot be created.
    func months(intersecting range: ClosedRange<Day>) throws -> [Month] {
        return try timePeriods(intersecting: range)
    }
    
}

