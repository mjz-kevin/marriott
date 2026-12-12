//
//  DateFormatter+Utils.swift
//  Common
//
//  Created by Ethan on 2025/10/30.
//

import Foundation

public enum DateFormat: RawRepresentable, Sendable, Hashable {

    public typealias RawValue = String

    public enum Delimiter: String, Sendable {
        case empty, space, dot, colon, slash, verticalBar, hyphen, underscore

        var symbol: String {
            switch self {
            case .empty: return ""
            case .space: return " "
            case .dot: return "."
            case .colon: return ":"
            case .slash: return "/"
            case .verticalBar: return "|"
            case .hyphen: return "-"
            case .underscore: return "_"
            }
        }
    }

    /// "HH:mm"
    case shortTime
    /// "HH:mm:ss"
    case mediumTime
    /// "HH:mm:ss.SSS"
    case longTime
    /// "EEEE dd/MM/yy"
    case weekDate
    /// "MM/yyyy"
    case monthYear
    /// Month-day format.
    ///  - "MMdd" monthDay(.empty)
    ///  - "MM/dd" monthDay(.slash)
    case monthDay(Delimiter)
    /// "yMMMd"
    case tinyDate
    /// "dd/MM/yy"
    case shortDate
    /// Medium format.
    /// - Note:
    ///   - "yyyyMMdd" medium(.empty)
    ///   - "yyyy-MM-dd" medium(.hyphen)
    case medium(Delimiter)
    /// "yyyy-MM-dd" Deprecated. Use medium(.hyphen) instead.
    case mediumDate
    /// "MMddyyyy"
    case compactDate
    /// "dd.MM.yyyy HH:mm:ss.SSS"
    case mediumDateDotLongTime
    /// "yyyy-MM-dd HH:mm"
    case mediumDateShortTime
    /// "yyyy-MM-dd HH:mm:ss"
    case mediumDateMediumTime
    /// "yyyy-MM-dd HH:mm:ss:SSS"
    case mediumDateLongTime
    /// "yyyy-MM-dd HH:mm:ss zzz"
    case mediumDateLongLongTime
    /// "yyyy-MM-dd'T'HH:mm:ssZ"
    case iso8601MediumDateMediumTime
    /// "yyyy-MM-dd'T'HH:mm:ss.SSSZ"
    case iso8601MediumDateLongTime

    case custom(String)

    public init?(rawValue: String) {
        fatalError("init(rawValue:) has not been implemented")
    }

    public var rawValue: String {
        switch self {
        case .shortTime: return "HH:mm"
        case .mediumTime: return "HH:mm:ss"
        case .longTime: return "HH:mm:ss.SSS"
        case .weekDate: return "EEEE dd/MM/yy"
        case .monthYear: return "MM/yyyy"
        case .monthDay(let delimiter): return "MM" + delimiter.symbol + "dd"
        case .tinyDate: return "yMMMd"
        case .shortDate: return "dd/MM/yy"
        case .mediumDate: return "yyyy-MM-dd"
        case .compactDate: return "MMddyyyy"
        case .medium(let delimiter): return "yyyy" + delimiter.symbol + "MM" + delimiter.symbol + "dd"
        case .mediumDateDotLongTime: return "dd.MM.yyyy HH:mm:ss.SSS"
        case .mediumDateShortTime: return "yyyy-MM-dd HH:mm"
        case .mediumDateMediumTime: return "yyyy-MM-dd HH:mm:ss"
        case .mediumDateLongTime: return "yyyy-MM-dd HH:mm:ss:SSS"
        case .mediumDateLongLongTime: return "yyyy-MM-dd HH:mm:ss zzz"
        case .iso8601MediumDateMediumTime: return "yyyy-MM-dd'T'HH:mm:ssZ"
        case .iso8601MediumDateLongTime: return "yyyy-MM-dd'T'HH:mm:ss.SSSZ"
        case let .custom(formatString): return formatString
        }
    }
}

public extension DateFormatter {
    
    static let chinaLocale = "zh_CN"
    
    /// Return a custom formatted date.
    ///
    /// - Parameters:
    ///   - string: The original date string
    ///   - format: The custom format
    ///   - timeZone: The custom timezone
    ///   - locale: The custom locale
    /// - Returns: An optional formatted date
    static func date(string: String,
                     format: DateFormat = .iso8601MediumDateLongTime,
                     timeZone: TimeZone = TimeZone.utc,
                     locale: String = DateFormatter.chinaLocale) -> Date? {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = format.rawValue
        dateFormatter.timeZone = timeZone
        dateFormatter.locale = Locale(identifier: locale)
        return dateFormatter.date(from: string)
    }
    
    static func string(date: Date,
                       format: DateFormat = .iso8601MediumDateLongTime,
                       timeZone: TimeZone = TimeZone.utc,
                       locale: String = DateFormatter.chinaLocale) -> String {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = format.rawValue
        dateFormatter.timeZone = timeZone
        dateFormatter.locale = Locale(identifier: locale)
        return dateFormatter.string(from: date)
    }
    
    static func stringFromLocalizedTemplate(date: Date,
                                            format: DateFormat = .iso8601MediumDateLongTime,
                                            timeZone: TimeZone = TimeZone.gmt8,
                                            locale: Locale = .current) -> String {
        let dateFormatter = DateFormatter()
        dateFormatter.locale = locale
        dateFormatter.timeZone = timeZone
        dateFormatter.setLocalizedDateFormatFromTemplate(format.rawValue)
        return dateFormatter.string(from: date)
    }
}

public extension TimeZone {

    private enum DateTimeZone: Int {
        case utc = 0
        case gmt8 = 28800
    }

    static let utc: TimeZone = TimeZone(secondsFromGMT: DateTimeZone.utc.rawValue) ?? TimeZone.current
    static let gmt8: TimeZone = TimeZone(secondsFromGMT: DateTimeZone.gmt8.rawValue) ?? TimeZone.current
}
