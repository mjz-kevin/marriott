//
//  LocalDateFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/26/25.
//

import Common
import Foundation

/// A FormatStyle that formats LocalDate values for display in SwiftUI Text views.
struct LocalDateFormatStyle: FormatStyle {
    typealias FormatInput = LocalDate
    typealias FormatOutput = String
    
    /// The underlying Date.FormatStyle used for formatting dates
    private let dateFormatStyle: Date.FormatStyle
    
    /// Creates a format style that wraps a Date.FormatStyle
    /// - Parameter dateFormatStyle: The Date.FormatStyle to use for formatting the LocalDate's reference date
    init(for dateFormatStyle: Date.FormatStyle) {
        self.dateFormatStyle = dateFormatStyle
    }
    
    /// Formats the LocalDate using the wrapped FormatStyle
    func format(_ value: LocalDate) -> String {
        // Create a temporary date from the LocalDate components
        let calendar = Calendar(identifier: .gregorian)
//        calendar.timeZone = .gmt
        
        var components = DateComponents()
        components.year = value.year
        components.month = value.month
        components.day = value.day
        
        // This is guaranteed to succeed because LocalDate validates during init
        let date = calendar.date(from: components)!
        return dateFormatStyle.format(date)
    }
}

// MARK: - Static Format Properties

extension LocalDateFormatStyle {
    /// "MMM d" (e.g., "Jun 5")
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDate.monthDay", message: "Use .trips.localDate.monthDay for better discoverability")
    static var monthDay: LocalDateFormatStyle {
        LocalDateFormatStyle(for: .dateFormat.date.monthDay)
    }

    /// "MMM d, yyyy" (e.g., "Jun 5, 2024")
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDate.monthDayYear", message: "Use .trips.localDate.monthDayYear for better discoverability")
    static var monthDayYear: LocalDateFormatStyle {
        LocalDateFormatStyle(for: .dateFormat.date.monthDayYear)
    }

    /// "MMM dd, yyyy" (e.g., "Jun 05, 2024")
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDate.monthDayYearPadded", message: "Use .trips.localDate.monthDayYearPadded for better discoverability")
    static var monthDayYearPadded: LocalDateFormatStyle {
        LocalDateFormatStyle(for: .dateFormat.date.monthDayYearPadded)
    }

    /// "EEE MMM d" (e.g., "Mon Jun 5")
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalDate.weekdayMonthDay", message: "Use .trips.localDate.weekdayMonthDay for better discoverability")
    static var weekdayMonthDay: LocalDateFormatStyle {
        LocalDateFormatStyle(for: .dateFormat.date.weekdayMonthDay)
    }
    
}

// MARK: - FormatStyle Extension for Type Inference

extension FormatStyle where Self == LocalDateFormatStyle {
    /// "MMM d" (e.g., "Jun 5")
    static var monthDay: LocalDateFormatStyle {
        LocalDateFormatStyle.monthDay
    }
    
    /// "MMM d, yyyy" (e.g., "Jun 5, 2024")
    static var monthDayYear: LocalDateFormatStyle {
        LocalDateFormatStyle.monthDayYear
    }
    
    /// "MMM dd, yyyy" (e.g., "Jun 05, 2024")
    static var monthDayYearPadded: LocalDateFormatStyle {
        LocalDateFormatStyle.monthDayYearPadded
    }
    
    /// "EEE MMM d" (e.g., "Mon Jun 5")
    static var weekdayMonthDay: LocalDateFormatStyle {
        LocalDateFormatStyle.weekdayMonthDay
    }
    
}


