//
//  DayCollection.swift
//  CommonUI
//
//  Created by Paul Kim on 3/17/25.
//

import Foundation

extension Calendar {
    
    /// A protocol for time periods that can contain and provide access to calendar days.
    ///
    /// Types that conform to `DayCollection` represent calendar periods (like weeks, months, or years)
    /// that can be queried for their constituent days.
    public protocol DayCollection {
        typealias MatchingError = DayMatchingError
        
        /// Returns all days contained within this time period.
        ///
        /// - Returns: An array of `Calendar.Day` objects representing each day in the time period.
        var days: [Calendar.Day] { get throws }
        
        /// Returns a specific day that matches the provided date components within this time period.
        ///
        /// - Parameter dateComponents: The date components to match against.
        /// - Returns: A `Calendar.Day` representing the matched day.
        func day(matching dateComponents: DateComponents) throws -> Calendar.Day
        
        /// Returns all days within this time period that match the provided date components.
        ///
        /// - Parameter dateComponents: The date components to match against.
        /// - Returns: An array of `Calendar.Day` objects that match the specified criteria.
        func days(matching dateComponents: DateComponents) throws -> [Calendar.Day]
    }
    
    public enum DayMatchingError: Error {
        /// The day exists but is outside this time unit's range
        case dayOutsideRange
    }
    
}

public extension Calendar.DayCollection where Self: Calendar.TimePeriod {
    
    /// Returns all days contained within this time period.
    ///
    /// - Returns: An array of `Calendar.Day` objects representing each day in the time period.
    var days: [Calendar.Day] {
        get throws {
            return try days(matching: Self.periodAnchorComponents(calendar: calendar))
        }
    }
    
    /// Returns a specific `Calendar.Day` that matches the provided date components within this time period.
    ///
    /// - Parameter dateComponents: The date components to match against.
    /// - Returns: A `Calendar.Day` representing the matched day.
    func day(matching dateComponents: DateComponents) throws -> Calendar.Day {
        guard let date = calendar.date(from: dateComponents) else {
            throw Calendar.DateComponentsError.invalidDateComponents
        }
        
        let day = try Calendar.Day(containing: date, calendar: calendar)
        
        if contains(day) {
            return day
        } else {
            throw MatchingError.dayOutsideRange
        }
    }
    
    /// Returns all days within this time period that match the provided date components.
    ///
    /// - Parameter dateComponents: The date components to match against.
    /// - Returns: An array of `Calendar.Day` objects that match the specified criteria.
    func days(matching dateComponents: DateComponents) throws -> [Calendar.Day] {
        try timePeriods(matching: dateComponents)
    }
    
}
