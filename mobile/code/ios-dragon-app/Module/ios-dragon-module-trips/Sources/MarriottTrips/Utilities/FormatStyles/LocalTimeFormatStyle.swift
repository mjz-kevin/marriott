//
//  LocalTimeFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/26/25.
//

import Foundation

/// A FormatStyle that formats LocalTime values for display in SwiftUI Text views.
struct LocalTimeFormatStyle: FormatStyle, Sendable {
    typealias FormatInput = LocalTime
    typealias FormatOutput = String

    /// The underlying Date.FormatStyle used for formatting LocalTime
    let dateFormatStyle: Date.FormatStyle

    /// Creates a format style that wraps a Date.FormatStyle
    /// - Parameter dateFormatStyle: The Date.FormatStyle to use for formatting the LocalTime
    init(for dateFormatStyle: Date.FormatStyle) {
        self.dateFormatStyle = dateFormatStyle
    }

    /// Formats the LocalTime using the wrapped FormatStyle
    func format(_ value: LocalTime) -> String {
        // Create a reference date with the time components
        var components = DateComponents()
        components.hour = value.hour
        components.minute = value.minute
        components.second = value.second
//        components.timeZone = .gmt

        // Use a fixed reference date (2000-01-01) to avoid date-specific issues
        components.year = 2000
        components.month = 1
        components.day = 1

        guard let date = Calendar.current.date(from: components) else {
            // Fallback to ISO8601 format
            return String(format: "%02d:%02d:%02d", value.hour, value.minute, value.second)
        }

        return dateFormatStyle.format(date)
    }
}

// MARK: - Static Format Properties

extension LocalTimeFormatStyle {
    /// Locale-adaptive hour and minute format
    /// en-US: __3:00 PM__ or __15:00__
    /// zh-CN: __下午3:00__ or __15:00__
    @available(*, deprecated, renamed: "TripsFormatStyle.LocalTime.hourMinute", message: "Use .trips.localTime.hourMinute for better discoverability")
    static var hourMinute: LocalTimeFormatStyle {
        LocalTimeFormatStyle(for: .dateFormat.time.hourMinute)
    }
    
}

// MARK: - FormatStyle Extension for Type Inference

extension FormatStyle where Self == LocalTimeFormatStyle {
    /// Locale-adaptive hour and minute format
    /// en-US: __3:00 PM__ or __15:00__
    /// zh-CN: __下午3:00__ or __15:00__
    static var hourMinute: LocalTimeFormatStyle {
        LocalTimeFormatStyle.hourMinute
    }
}
