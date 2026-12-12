//
//  DateFormatters.swift
//  Common
//
//  Created by Bain Kennedy on 12/3/24.
//

import Foundation

@available(*, deprecated, message: "Use MarriottDate.formatted(_:)")
public enum BonvoyDateFormatterType {
    case long
    case general
    
    var formatter: DateFormatter {
        switch self {
        case .long:
            return .longFormat
        case .general:
            return .generalFormat
        }
    }
}

extension DateFormatter {
    static let longFormat: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateStyle = .long
        formatter.timeStyle = .none
        
        return formatter
    }()
    
    static let generalFormat: DateFormatter = {
        let formatter = DateFormatter()
        formatter.locale = Locale.current
        
        return formatter
    }()
}


public extension Date {
    @available(*, deprecated, message: "Use try MarriottDate(instant:).formatted(.longDate)")
    func string(format: BonvoyDateFormatterType) -> String {
        let formatter = format.formatter
        
        return formatter.string(from: self)
    }
    
    @available(*, deprecated, message: "Use DateFormatter.string with explicit wireFormat, timeZone, and locale")
    func string(format: BonvoyDateFormatterType, dateFormat: String) -> String {
        let formatter = format.formatter
        formatter.dateFormat = dateFormat
        return formatter.string(from: self)
    }
    
     var iso8601WithFractional: String {
        let dateFormatter = ISO8601DateFormatter()
         dateFormatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        
        return dateFormatter.string(from: self)
    }
    
    var mmddyyyy: String {
        let dateFormatter = ISO8601DateFormatter()
        dateFormatter.formatOptions = [.withFullDate]
        
        return dateFormatter.string(from: self)
    }
}

public extension Date {
    /// Returns a new Date by adding the given component/value to this Date.
    func adding(_ component: Calendar.Component,
                value: Int,
                calendar: Calendar = .current) -> Date {
        calendar.date(byAdding: component, value: value, to: self)!
    }
}

/// For GraphQL Functions
public extension String {
    static var currentDate: String {
        let date = Date()
        
        return date.iso8601WithFractional
    }
}
