//
//  Calendar+Shared.swift
//  Common
//

import Foundation

public extension Calendar {

    /// Namespace for shared, pre-configured calendar instances.
    enum Shared {
        /// Standard Gregorian calendar with the current timezone.
        public static let gregorian = Calendar(identifier: .gregorian)

        /// Gregorian calendar with GMT for calendar-day arithmetic.
        public static let gregorianGMT: Calendar = {
            var calendar = Calendar(identifier: .gregorian)
            calendar.timeZone = .gmt
            return calendar
        }()
    }

    static var shared: Shared.Type { Shared.self }

    static func gregorian(in timeZone: TimeZone) -> Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        return calendar
    }
}
