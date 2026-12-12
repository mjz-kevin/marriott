//
//  LocalTime.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/13/25.
//

import Foundation
import Common

/// A time representation that stores only hour, minute, and second components without date or timezone information.
///
/// LocalTime represents a time of day (e.g. "3:30 PM" or "15:30:00") as opposed to a specific moment in time. LocalTime stores
/// the time components directly and validates them during initialization to ensure they represent a valid time of day.
///
/// Example:
/// ```swift
/// let checkInTime = try LocalTime(hour: 15, minute: 0)
/// let currentTime = LocalTime.now()
/// let secondsUntil = currentTime.seconds(until: checkInTime)
/// if checkInTime > currentTime { showLateCheckIn() }
/// let formatted = checkInTime.formatted(.hourMinute) // "3:00 PM"
/// ```
struct LocalTime: Sendable, Codable {

    enum ParseError: Error {
        /// Provided components don't form a valid time
        case invalidTimeComponents(hour: Int, minute: Int, second: Int)
        /// Provided string doesn't match expected format
        case invalidFormat(String)
    }

    /// The hour component of the time
    let hour: Int
    /// The minute component of the time
    let minute: Int
    /// The second component of the time
    let second: Int
    
    /// Base date used for formatting operations (2000-01-01 00:00:00 GMT)
    private static let formattingBaseDate: Date = {
        var components = DateComponents()
        components.year = 2000
        components.month = 1
        components.day = 1
        components.hour = 0
        components.minute = 0
        components.second = 0
        
        return Calendar.shared.gregorianGMT.date(from: components)!
    }()

    /// Creates a LocalTime from hour, minute, and second components.
    ///
    /// - Parameters:
    ///   - hour: The hour component
    ///   - minute: The minute component
    ///   - second: The second component
    /// - Throws: `ParseError.invalidTimeComponents` if the components don't form a valid time
    init(hour: Int, minute: Int, second: Int = 0) throws {
        let calendar = Calendar.shared.gregorianGMT

        guard let hourRange = calendar.maximumRange(of: .hour),
              let minuteRange = calendar.maximumRange(of: .minute),
              let secondRange = calendar.maximumRange(of: .second),
              hourRange.contains(hour),
              minuteRange.contains(minute),
              secondRange.contains(second) else {
            throw ParseError.invalidTimeComponents(hour: hour, minute: minute, second: second)
        }

        self.hour = hour
        self.minute = minute
        self.second = second
    }
    
    /// Creates a LocalTime by extracting hour, minute, and second components from the given Date.
    /// - Parameters:
    ///   - date: The Date to extract components from
    ///   - timeZone: The timezone used to determine what time of day the Date represents.
    ///               Defaults to the current timezone.
    /// - Note: LocalTime itself is timezone-agnostic. The timezone parameter only affects
    ///         how the Date is interpreted during extraction.
    init(from date: Date, timeZone: TimeZone = .current) {
        var calendar = Calendar.shared.gregorian
        calendar.timeZone = timeZone
        let components = calendar.dateComponents([.hour, .minute, .second], from: date)

        // The Gregorian calendar always returns non-nil hour/minute/second components for any Date value
        self.hour = components.hour!
        self.minute = components.minute!
        self.second = components.second!
    }
}

// MARK: - Static Initializers

extension LocalTime {

    /// Returns the current time as a LocalTime in the specified timezone.
    ///
    /// - Parameter timeZone: The timezone to use for determining "now". Defaults to the current timezone.
    /// - Returns: A LocalTime representing the current time in the specified timezone
    static func now(in timeZone: TimeZone = .current) -> LocalTime {
        return LocalTime(from: .now, timeZone: timeZone)
    }

}

// MARK: - Formatting

extension LocalTime {

    /// Returns a formatted string representation of this LocalTime using the specified format style.
    ///
    /// - Parameter formatStyle: The `LocalTimeFormatStyle` to use for formatting
    /// - Returns: A formatted string representation of the time
    ///
    /// Example:
    /// ```swift
    /// let time = LocalTime(hour: 15, minute: 30)
    /// let formatted = time.formatted(.hourMinute) // "3:30 PM"
    /// ```
    func formatted(_ formatStyle: LocalTimeFormatStyle) -> String {
        return formatStyle.format(self)
    }

}

//// MARK: - Date Conversion
//
//extension LocalTime {
//
//    /// Combines this LocalTime with a LocalDate to create a Date in the specified timezone.
//    ///
//    /// - Parameters:
//    ///   - date: The LocalDate to combine with this time
//    ///   - timeZone: The timezone to interpret the date and time in. Defaults to current timezone.
//    /// - Returns: A Date representing the specified date and time in the given timezone
//    func toDate(on date: LocalDate, in timeZone: TimeZone = .current) -> Date {
//        let calendar = Calendar.gregorian(in: timeZone)
//
//        var components = DateComponents()
//        components.year = date.year
//        components.month = date.month
//        components.day = date.day
//        components.hour = hour
//        components.minute = minute
//        components.second = second
//        components.timeZone = timeZone
//
//        // This is guaranteed because we validated both LocalDate and LocalTime during init
//        return calendar.date(from: components)!
//    }
//
//}


// MARK: - Time Arithmetic

extension LocalTime {
    
    /// Returns a new LocalTime by adding the specified time components.
    ///
    /// - Parameters:
    ///   - hours: Hours to add (default 0)
    ///   - minutes: Minutes to add (default 0)
    ///   - seconds: Seconds to add (default 0)
    /// - Returns: A new LocalTime with the components added, properly handling wrap-around
    ///
    /// Example:
    /// ```swift
    /// let time = LocalTime(hour: 23, minute: 30)
    /// let nextDay = time.adding(hours: 2)          // 1:30 AM (wraps around)
    /// let earlier = time.adding(minutes: -45)      // 10:45 PM
    /// ```
    func adding(hours: Int = 0, minutes: Int = 0, seconds: Int = 0) -> LocalTime {
        // Create a reference date (any date works since we only care about time)
        var components = DateComponents()
        components.year = 2000
        components.month = 1
        components.day = 1
        components.hour = self.hour
        components.minute = self.minute
        components.second = self.second
        
        let calendar = Calendar.shared.gregorianGMT
        let referenceDate = calendar.date(from: components)!
        
        // Add the time components - Calendar handles wrap-around
        let newDate = calendar.date(byAdding: DateComponents(hour: hours, minute: minutes, second: seconds), to: referenceDate)!
        
        // Extract the resulting time
        let newComponents = calendar.dateComponents([.hour, .minute, .second], from: newDate)
        
        // Safe to force unwrap - calendar always returns these components
        return try! LocalTime(
            hour: newComponents.hour!,
            minute: newComponents.minute!,
            second: newComponents.second!
        )
    }
    
    /// Calculates the time interval between this time and another LocalTime.
    ///
    /// - Parameter other: The other LocalTime to compare to
    /// - Returns: The time interval in seconds from `other` to `self`. Negative if `other` is after `self`.
    /// - Note: This assumes both times are on the same day. For times that cross midnight, the result may be unexpected.
    func timeInterval(since other: LocalTime) -> TimeInterval {
        let selfTime = Measurement(value: Double(hour), unit: UnitDuration.hours)
            + Measurement(value: Double(minute), unit: .minutes)
            + Measurement(value: Double(second), unit: .seconds)
        
        let otherTime = Measurement(value: Double(other.hour), unit: UnitDuration.hours)
            + Measurement(value: Double(other.minute), unit: .minutes)
            + Measurement(value: Double(other.second), unit: .seconds)
        
        return selfTime.converted(to: .seconds).value - otherTime.converted(to: .seconds).value
    }

    /// Calculates the time interval from this time until another LocalTime.
    ///
    /// - Parameter other: The other LocalTime to compare to
    /// - Returns: The time interval in seconds from `self` to `other`. Negative if `other` is before `self`.
    func timeInterval(until other: LocalTime) -> TimeInterval {
        return other.timeInterval(since: self)
    }
    
}

// MARK: - Comparable

extension LocalTime: Comparable {

    static func < (lhs: Self, rhs: Self) -> Bool {
        if lhs.hour != rhs.hour {
            return lhs.hour < rhs.hour
        } else if lhs.minute != rhs.minute {
            return lhs.minute < rhs.minute
        } else {
            return lhs.second < rhs.second
        }
    }

}

// MARK: - Hashable

extension LocalTime: Hashable {

    func hash(into hasher: inout Hasher) {
        hasher.combine(hour)
        hasher.combine(minute)
        hasher.combine(second)
    }
}

// MARK: - ParseStrategy Support

extension LocalTime {
    
    /// Creates a LocalTime by parsing a string using the specified parse strategy
    ///
    /// - Parameters:
    ///   - value: The string to parse
    ///   - strategy: The parse strategy to use
    /// - Throws: `ParseError` if the string cannot be parsed
    init<T: ParseStrategy>(_ value: T.ParseInput, strategy: T) throws where T.ParseOutput == LocalTime {
        self = try strategy.parse(value)
    }
}


// MARK: - Old Implementation (To Be Removed)

/*
struct _LocalTime: Equatable, Hashable, Sendable {
    
    enum ParseError: Error {
        /// Provided string does not match format HH:MM:SS
        case invalidFormat(String)
        /// Provided string does not correspond to a valid time
        case invalidTime(String)
        /// Provided date fails to provide necessary components
        case invalidDate(Date)
    }
    
    let hour: Int
    let minute: Int
    let second: Int
    let rawValue: String
    
    // TODO: ideally, we'd have this upfront
//    let timeZone: TimeZone
    
    /// Initialize from a string `"HH:MM:SS"`.
    init(from timeString: String, calendar: Calendar = .shared.gregorian) throws {
        let stringSegments = timeString
            .split(separator: ":")
        
        guard stringSegments.count == 3 else {
            throw ParseError.invalidFormat(timeString)
        }
        
        let hourString = stringSegments[0]
        let minuteString = stringSegments[1]
        let secondString = stringSegments[2]
        
        guard hourString.count == 2,
              minuteString.count == 2,
              secondString.count == 2,
              let hour = Int(hourString),
              let minute = Int(minuteString),
              let second = Int(secondString) else {
            throw ParseError.invalidFormat(timeString)
        }
        
        guard calendar.maximumRange(of: .hour)?.contains(hour) == true,
              calendar.maximumRange(of: .minute)?.contains(minute) == true,
              calendar.maximumRange(of: .second)?.contains(second) == true else {
            throw ParseError.invalidTime(timeString)
        }
        
        self.hour = hour
        self.minute = minute
        self.second = second
        self.rawValue = timeString
    }
    
    /// Initialize from hour, minute, and second components
    init(hour: Int, minute: Int, second: Int = 0, calendar: Calendar = .shared.gregorian) throws {
        guard calendar.maximumRange(of: .hour)?.contains(hour) == true,
              calendar.maximumRange(of: .minute)?.contains(minute) == true,
              calendar.maximumRange(of: .second)?.contains(second) == true else {
            throw ParseError.invalidTime("\(hour):\(minute):\(second)")
        }
        
        self.hour = hour
        self.minute = minute
        self.second = second
        self.rawValue = String(format: "%02d:%02d:%02d", hour, minute, second)
    }
    
    /// Initialize from various flexible string formats like "3:00 PM", "15:00", "3pm", etc.
    init(parsing timeString: String, calendar: Calendar = .shared.gregorian) throws {
        let trimmed = timeString.trimmingCharacters(in: .whitespacesAndNewlines)
        
        // Try to parse 24-hour format first (e.g., "15:00" or "15:00:00")
        if let colonIndex = trimmed.firstIndex(of: ":") {
            let hourString = String(trimmed[..<colonIndex])
            let remainder = String(trimmed[trimmed.index(after: colonIndex)...])
            
            // Check if it's already in 24-hour format
            if let hour = Int(hourString), hour >= 0 && hour <= 23 {
                let components = remainder.split(separator: ":")
                if components.count >= 1, let minute = Int(components[0]) {
                    let second = components.count > 1 ? Int(components[1]) ?? 0 : 0
                    try self.init(hour: hour, minute: minute, second: second, calendar: calendar)
                    return
                }
            }
        }
        
        // Parse 12-hour format with AM/PM
        let lowercased = trimmed.lowercased()
        let isPM = lowercased.contains("pm") || lowercased.contains("p.m.")
        let isAM = lowercased.contains("am") || lowercased.contains("a.m.")
        
        // Remove AM/PM markers and extra spaces
        let cleanedTime = trimmed
            .replacingOccurrences(of: "(?i)(a\\.?m\\.?|p\\.?m\\.?)", with: "", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
        
        // Handle formats like "3pm" or "3:00pm"
        if let colonIndex = cleanedTime.firstIndex(of: ":") {
            let hourString = String(cleanedTime[..<colonIndex])
            let minuteString = String(cleanedTime[cleanedTime.index(after: colonIndex)...])
                .trimmingCharacters(in: .whitespacesAndNewlines)
            
            if let hour12 = Int(hourString), let minute = Int(minuteString) {
                var hour24 = hour12
                if isPM && hour12 != 12 {
                    hour24 += 12
                } else if isAM && hour12 == 12 {
                    hour24 = 0
                }
                try self.init(hour: hour24, minute: minute, second: 0, calendar: calendar)
                return
            }
        } else if let hour12 = Int(cleanedTime) {
            // Handle formats like "3pm"
            var hour24 = hour12
            if isPM && hour12 != 12 {
                hour24 += 12
            } else if isAM && hour12 == 12 {
                hour24 = 0
            }
            try self.init(hour: hour24, minute: 0, second: 0, calendar: calendar)
            return
        }
        
        throw ParseError.invalidFormat(timeString)
    }
    
    init(from date: Date, calendar: Calendar = .shared.gregorian) throws {
        let components = calendar.dateComponents([.hour, .minute, .second], from: date)
        
        guard let hour = components.hour,
              let minute = components.minute,
              let second = components.second else {
            throw ParseError.invalidDate(date)
        }
        
        self.hour = hour
        self.minute = minute
        self.second = second
        self.rawValue = "\(hour):\(minute):\(second)"
    }
    
    /// Returns a formatted string representation of the LocalTime using a LocalTimeFormatStyle.
    func formatted(_ formatStyle: LocalTimeFormatStyle) -> String {
        return formatStyle.format(self)
    }
    
    /// Returns the ISO8601 string representation (HH:mm:ss) for data serialization.
    func iso8601String() -> String {
        return String(format: "%02d:%02d:%02d", hour, minute, second)
    }
    
    @available(*, deprecated, message: "Use formatted(_:) or iso8601String() instead")
    func string(using dateFormat: String = "HH:mm:ss", calendar: Calendar = .shared.gregorian) throws -> String {
        var components = DateComponents()
        components.hour = hour
        components.minute = minute
        components.second = second
        
        guard let date = calendar.date(from: components) else {
            throw ParseError.invalidTime(rawValue)
        }
        
        // Format with the requested pattern
        let formatter = DateFormatter()
        formatter.dateFormat = dateFormat
        formatter.calendar = calendar
        return formatter.string(from: date)
    }
    
}
*/

//extension TripsUXLGraph.Time {
//    
//    func asLocalTime() throws -> LocalTime {
//        try LocalTime(from: self)
//    }
//    
//}

// MARK: - Date Extension

extension Date {
    
    /// Converts this Date to a LocalTime in the specified timezone
    ///
    /// - Parameters:
    ///   - timeZone: The timezone to use for extracting time components
    /// - Returns: A LocalTime representing the time portion of this Date in the specified timezone
    func asLocalTime(in timeZone: TimeZone = .current) -> LocalTime {
        return LocalTime(from: self, timeZone: timeZone)
    }
    
    // Old implementation - commented out for reference
    /*
    func asLocalTime(in timeZone: TimeZone = .current, calendar: Calendar = .shared.gregorian) throws -> LocalTime {
        let formatter = DateFormatter.iso8601TimeOnly
        formatter.timeZone = timeZone
        let timeString = formatter.string(from: self)
        return try LocalTime(from: timeString)
    }
    */
}

// MARK: - Encoding

extension LocalTime {
    /// Encodes the LocalTime using the specified format style
    func encode<F: FormatStyle>(using formatStyle: F) -> String where F.FormatInput == Date, F.FormatOutput == String {
        var components = DateComponents()
        components.hour = hour
        components.minute = minute
        components.second = second
        
        let date = Calendar.shared.gregorianGMT.date(byAdding: components, to: Self.formattingBaseDate)!
        return formatStyle.format(date)
    }
}
