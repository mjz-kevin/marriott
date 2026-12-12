//
//  TimePeriod.swift
//  CommonUI
//
//  Created by Paul Kim on 3/6/25.
//

import Foundation

extension Calendar {
    
    /// A protocol that defines a time period within a calendar.
    ///
    /// Time periods are discrete units of time like days, weeks, months, etc. They have a defined
    /// date range and provide methods for comparing with and navigating to other time periods.
    public protocol TimePeriod: Hashable, Sendable, Identifiable, Comparable {
        
        /// The calendar component that this time period represents.
        static var calendarComponent: Component { get }
        
//        // TODO: documentation (may not contain enough to create a Date)
        var dateComponents: DateComponents { get }
        
        /// Returns date components that define the anchor point of this type of time period.
        ///
        /// These components specify what constitutes the beginning of a time period. Calendar uses
        /// these components to identify and enumerate time periods in a date range.
        ///
        /// For example:
        /// - For a `Day`, this might return components with hour: 0, minute: 0, second: 0
        /// - For a `Month`, this might return components with day: 1, hour: 0, minute: 0, second: 0
        /// - For a `Year`, this might return components with month: 1, day: 1, hour: 0, minute: 0, second: 0
        ///
        /// - Parameter calendar: The calendar to use for creating the components.
        /// - Returns: Date components that can be used to identify the start of this type of time period.
        static func periodAnchorComponents(calendar: Calendar) -> DateComponents
        
        /// Creates a time period containing the specified date.
        ///
        /// - Parameters:
        ///   - date: The date that should be contained within the time period.
        ///   - calendar: The calendar to use for date calculations.
        /// - Throws: An error if the time period cannot be created.
        init(containing date: Date, calendar: Calendar) throws
        
        /// The date range representing this time period.
        var dateRange: Range<Date> { get }
        
        /// The start date of this time period.
        var startDate: Date { get }
        
        /// The end date of this time period.
        var endDate: Date { get }
        
        /// The calendar used for date calculations.
        var calendar: Calendar { get }
        
        /// The position of this time period relative to the current date.
        var position: TimePosition { get }
        
        /// Determines if this time period contains the provided date.
        ///
        /// - Parameter date: The date to check.
        /// - Returns: `true` if this time period contains the provided date.
        func contains(_ date: Date) -> Bool
        
        /// Determines if this time period contains the provided range of dates.
        ///
        /// - Parameter range: The range of dates to check.
        /// - Returns: `true` if this time period fully contains the provided range of dates.
        func contains(_ range: Range<Date>) -> Bool
        
        /// Determines if this time period contains the provided closed range of dates.
        ///
        /// - Parameter range: The closed range of dates to check.
        /// - Returns: `true` if this time period fully contains the provided closed range of dates.
        func contains(_ range: ClosedRange<Date>) -> Bool
        
        /// Determines if this time period contains another time period.
        ///
        /// - Parameter other: The time period to check.
        /// - Returns: `true` if this time period fully contains the other time period.
        func contains<T: Calendar.TimePeriod>(_ other: T) -> Bool
        
        /// Determines if this time period contains the provided closed range of time periods.
        ///
        /// - Parameter range: The closed range of time periods to check.
        /// - Returns: `true` if this time period fully contains the provided closed range of time periods.
        func contains<T: Calendar.TimePeriod>(_ range: ClosedRange<T>) -> Bool
        
        /// Determines if this time period is contained within another time period.
        ///
        /// - Parameter other: The time period to check.
        /// - Returns: `true` if this time period is fully contained within the other time period.
        func isContained<T: Calendar.TimePeriod>(in other: T) -> Bool
        
        /// Determines if this time period is contained within a closed range of time periods.
        ///
        /// - Parameter range: The closed range of time periods to check.
        /// - Returns: `true` if this time period is fully contained within a closed range of time periods.
        func isContained<T: Calendar.TimePeriod>(in range: ClosedRange<T>) -> Bool
        
        /// Determines if this time period is contained within a range of dates.
        ///
        /// - Parameter range: The range of dates to check.
        /// - Returns: `true` if this time period is fully contained within a range of dates.
        func isContained(in range: Range<Date>) -> Bool
        
        /// Determines if this time period is contained within a closed range of dates.
        ///
        /// - Parameter range: The closed range of dates to check.
        /// - Returns: `true` if this time period is fully contained within a closed range of dates.
        func isContained(in range: ClosedRange<Date>) -> Bool
        
        /// Determines if this time period overlaps with another time period.
        ///
        /// - Parameter other: The time period to check.
        /// - Returns: `true` if this time period overlaps with the other time period.
        func overlaps<T: Calendar.TimePeriod>(with other: T) -> Bool
        
        /// Returns the next time period.
        ///
        /// - Returns: The next time period.
        /// - Throws: An error if the next time period cannot be created.
        func next() throws -> Self
        
        /// Returns the previous time period.
        ///
        /// - Returns: The previous time period.
        /// - Throws: An error if the previous time period cannot be created.
        func previous() throws -> Self
        
        /// Advances the time period by the specified count.
        ///
        /// - Parameter count: The number of time periods to advance. Negative values move backward in time.
        /// - Returns: The advanced time period.
        /// - Throws: An error if the advanced time period cannot be created.
        func advance(by count: Int) throws -> Self
        
        /// Returns the current time period.
        ///
        /// - Parameter calendar: The calendar to use for date calculations.
        /// - Returns: The current time period.
        /// - Throws: An error if the current time period cannot be created.
        static func current(calendar: Calendar) throws -> Self
        
    }
    
    /// The position of a time period relative to the current date.
    public enum TimePosition {
        case past
        case current
        case future
    }
    
    public enum DateComponentsError: Error {
        /// Cannot get range of component.
        case invalidComponentRange
        
        /// Provided date components don't represent a valid date in this calendar.
        case invalidDateComponents
    }
    
    /// Returns a time period of the specified type containing the given date.
    ///
    /// - Parameter date: The date that should be contained within the time period.
    /// - Returns: A time period containing the specified date.
    /// - Throws: An error if the time period cannot be created.
    func timePeriod<T: TimePeriod>(containing date: Date) throws -> T {
        return try T(containing: date, calendar: self)
    }
    
    /// Returns a time period of the specified type containing another time period.
    ///
    /// - Parameter period: The time period that should be contained.
    /// - Returns: A time period containing the specified time period.
    /// - Throws: An error if the time period cannot be created.
    func timePeriod<T: TimePeriod, U: TimePeriod>(containing period: U) throws -> T {
        return try timePeriod(containing: period.startDate)
    }
    
    /// Returns the next time period after the specified time period.
    ///
    /// - Parameter period: The time period to get the next time period after.
    /// - Returns: The next time period.
    /// - Throws: An error if the next time period cannot be created.
    func nextTimePeriod<T: TimePeriod>(after period: T) throws -> T {
        return try T(containing: period.endDate, calendar: self)
    }
    
    /// Returns the next time period after the specified date.
    ///
    /// - Parameter date: The date to get the next time period after.
    /// - Returns: The next time period.
    /// - Throws: An error if the next time period cannot be created.
    func nextTimePeriod<T: TimePeriod>(after date: Date) throws -> T {
        return try T(containing: date, calendar: self)
            .next()
    }
    
    /// Returns all time periods that intersect with the given date range.
    ///
    /// - Parameter range: The date range to find intersecting time periods for.
    /// - Returns: An array of time periods that intersect with the date range.
    /// - Throws: An error if the time periods cannot be created.
    func timePeriods<T: TimePeriod>(intersecting range: Range<Date>) throws -> [T] {
        guard !range.isEmpty else { return [] }
        
        let matchingDates = dates(
            byMatching: T.periodAnchorComponents(calendar: self),
            /// `startingAt` date is not included in the matching as specified by `Calendar.SearchDirection.forward`,
            /// which states "Search for a date later in time than the start date."
            startingAt: range.lowerBound,
            in: range,
            /// Handles situations where the exact time you're looking for doesn't exist (like during DST transitions or invalid dates)
            /// `.nextTime` jumps to the next available time.
            /// For example, matching 2:30 AM during spring-forward will return 3:00 AM
            matchingPolicy: .nextTime,
            /// Handles when a time occurs twice (like during fall-back DST transitions):
            /// `.first` returns the first occurrence of a repeated time.
            /// For example, when 1:30 AM happens twice during fall-back, returns the first 1:30 AM
            repeatedTimePolicy: .first
        )
        
        return try ([range.lowerBound] + matchingDates)
            .map {
                do {
                    let timePeriod: T = try timePeriod(containing: $0)
                    return timePeriod
                } catch {
                    throw error
                }
            }
            .sorted()
    }
    
    /// Returns all time periods that intersect with the given range of time periods.
    ///
    /// - Parameter range: The date range to find intersecting time periods for.
    /// - Returns: An array of time periods that intersect with the date range.
    /// - Throws: An error if the time periods cannot be created.
    func timePeriods<T: TimePeriod, U: TimePeriod>(intersecting range: Range<U>) throws -> [T] {
        return try timePeriods(intersecting: range.lowerBound.startDate..<range.upperBound.endDate)
    }
    
    /// Returns all time periods that intersect with the given range of dates.
    ///
    /// - Parameter range: The closed date range to find intersecting time periods for.
    /// - Returns: An array of time periods that intersect with the date range.
    /// - Throws: An error if the time periods cannot be created.
    func timePeriods<T: TimePeriod>(intersecting range: ClosedRange<Date>) throws -> [T] {
        let timePeriods: [T] = try timePeriods(intersecting: range.lowerBound..<range.upperBound)
        let upperBoundTimeLimit: T = try timePeriod(containing: range.upperBound)
        return timePeriods + [upperBoundTimeLimit]
    }
    
    /// Returns all time periods that intersect with the given range of time periods.
    ///
    /// - Parameter range: The closed time period range to find intersecting time periods for.
    /// - Returns: An array of time periods that intersect with the time period range.
    /// - Throws: An error if the time periods cannot be created.
    func timePeriods<T: TimePeriod, U: TimePeriod>(intersecting range: ClosedRange<U>) throws -> [T] {
        let timePeriods: [T] = try timePeriods(intersecting: range.lowerBound.startDate..<range.upperBound.endDate)
        let upperBoundTimeLimit: T = try timePeriod(containing: range.upperBound)
        return timePeriods + [upperBoundTimeLimit]
    }

}


public extension Calendar.TimePeriod {

    var id: Int { hashValue }
    
    static func < (lhs: Self, rhs: Self) -> Bool {
        lhs.startDate < rhs.startDate
    }
    
    var startDate: Date {
        dateRange.lowerBound
    }
    
    var endDate: Date {
        dateRange.upperBound
    }
    
    var position: Calendar.TimePosition {
        let now = Date.now
        switch now {
        case ..<startDate:
            return .future
        case dateRange:
            return .current
        default:
            return .past
        }
    }
    
    func contains(_ date: Date) -> Bool {
        return dateRange.contains(date)
    }
    
    func contains(_ range: Range<Date>) -> Bool {
        return dateRange.contains(range)
    }
    
    func contains(_ range: ClosedRange<Date>) -> Bool {
        return dateRange.contains(range)
    }
    
    func contains<T: Calendar.TimePeriod>(_ other: T) -> Bool {
        return dateRange.contains(other.dateRange)
    }
    
    func contains<T: Calendar.TimePeriod>(_ range: ClosedRange<T>) -> Bool {
        return dateRange.contains(range.dateRange)
    }
    
    func isContained<T: Calendar.TimePeriod>(in other: T) -> Bool {
        return other.dateRange.contains(dateRange)
    }
    
    func isContained<T: Calendar.TimePeriod>(in range: ClosedRange<T>) -> Bool {
        return range.dateRange.contains(dateRange)
    }
    
    func isContained(in range: Range<Date>) -> Bool {
        return range.contains(dateRange)
    }
    
    func isContained(in range: ClosedRange<Date>) -> Bool {
        return range.contains(dateRange)
    }
    
    func overlaps<T: Calendar.TimePeriod>(with other: T) -> Bool {
        return dateRange.overlaps(other.dateRange)
    }
    
    func previous() throws -> Self {
        try advance(by: -1)
    }
    
    func next() throws -> Self {
        try advance(by: 1)
    }
    
    func advance(by count: Int) throws -> Self {
        guard let newDate = calendar.date(byAdding: Self.calendarComponent, value: count, to: startDate) else {
            fatalError()
        }
        return try Self(containing: newDate, calendar: calendar)
    }
    
    func timePeriods<T: Calendar.TimePeriod>(matching dateComponents: DateComponents) throws -> [T] {
        let matchingDates = calendar.dates(
            byMatching: dateComponents,
            /// `startingAt` date is not included in the matching as specified by `Calendar.SearchDirection.forward`,
            /// which states "Search for a date later in time than the start date." So subtracting one second here to include the
            /// `startDate` of the `TimePeriod`.
            startingAt: startDate.addingTimeInterval(-1),
            in: dateRange,
            /// Handles situations where the exact time you're looking for doesn't exist (like during DST transitions or invalid dates)
            /// `.nextTime` jumps to the next available time.
            /// For example, matching 2:30 AM during spring-forward will return 3:00 AM
            matchingPolicy: .nextTime,
            /// Handles when a time occurs twice (like during fall-back DST transitions):
            /// `.first` returns the first occurrence of a repeated time.
            /// For example, when 1:30 AM happens twice during fall-back, returns the first 1:30 AM
            repeatedTimePolicy: .first
        )
        
        return try matchingDates.map { date in
            try T(containing: date, calendar: calendar)
        }
    }
    
    static func current(calendar: Calendar = .current) throws -> Self {
        return try Self(containing: .now, calendar: calendar)
    }
    
}


extension Range<Date> {
    func contains(_ other: Range<Date>) -> Bool {
        return self.lowerBound <= other.lowerBound && self.upperBound >= other.upperBound
    }

    func contains(_ other: ClosedRange<Date>) -> Bool {
        return self.lowerBound <= other.lowerBound && self.upperBound > other.upperBound
    }
    
    func contains<T: Calendar.TimePeriod>(_ timePeriod: T) -> Bool {
        return contains(timePeriod.dateRange)
    }
    
    func contains<T: Calendar.TimePeriod>(_ range: ClosedRange<T>) -> Bool {
        return contains(range.dateRange)
    }
    
}

extension ClosedRange<Date> {
    func contains(_ other: Range<Date>) -> Bool {
        return self.lowerBound <= other.lowerBound && self.upperBound >= other.upperBound
    }

    func contains(_ other: ClosedRange<Date>) -> Bool {
        return self.lowerBound <= other.lowerBound && self.upperBound >= other.upperBound
    }
    
    func contains<T: Calendar.TimePeriod>(_ timePeriod: T) -> Bool {
        return contains(timePeriod.startDate...timePeriod.endDate)
    }
    
    func contains<T: Calendar.TimePeriod>(_ range: ClosedRange<T>) -> Bool {
        return contains(range.dateRange)
    }
}

public extension ClosedRange where Bound: Calendar.TimePeriod {
    var dateRange: Range<Date> {
        return lowerBound.startDate..<upperBound.endDate
    }
}
