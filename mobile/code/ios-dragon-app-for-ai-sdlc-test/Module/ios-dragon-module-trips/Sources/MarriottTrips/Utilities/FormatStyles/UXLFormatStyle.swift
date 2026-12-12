//
//  UXLFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/27/25.
//

import Foundation

/// Format styles for UXL GraphQL data serialization
enum UXLFormatStyle {
    /// "2024-06-05"
    static var date: Date.ISO8601FormatStyle {
        Date.ISO8601FormatStyle()
            .year()
            .month()
            .day()
            .dateSeparator(.dash)
    }
    
    /// "15:00:00"
    static var time: Date.ISO8601FormatStyle {
        Date.ISO8601FormatStyle()
            .time(includingFractionalSeconds: false)
            .timeSeparator(.colon)
    }
    
    /// "2024-06-05T15:00:00Z"
    static var dateTime: Date.ISO8601FormatStyle {
        Date.ISO8601FormatStyle()
            .year()
            .month()
            .day()
            .time(includingFractionalSeconds: false)
            .dateSeparator(.dash)
            .timeSeparator(.colon)
            .timeZone(separator: .omitted)
    }
}

// MARK: - FormatStyle Extension

extension FormatStyle where Self == Date.ISO8601FormatStyle {
    /// Access UXL GraphQL formatting configurations through FormatStyle
    static var uxl: UXLFormatStyle.Type { UXLFormatStyle.self }
}
