//
//  PhoneNumberFormatStyle.swift
//  Common
//

import Foundation

/// `FormatStyle` wrapper around `PhoneNumberFormatter.formatForDisplay`, for `Text(_:format:)`
/// and `String.formatted(_:)`. Formatting rules stay in `PhoneNumberFormatter`.
public struct PhoneNumberFormatStyle: FormatStyle, Sendable {
    public var countryCode: String?
    
    public init(countryCode: String? = nil) {
        self.countryCode = countryCode
    }
    
    public func format(_ value: String) -> String {
        PhoneNumberFormatter.formatForDisplay(value, countryCode: countryCode)
    }
}

public extension FormatStyle where Self == PhoneNumberFormatStyle {
    static var phoneNumber: PhoneNumberFormatStyle { PhoneNumberFormatStyle() }
    
    static func phoneNumber(countryCode: String?) -> PhoneNumberFormatStyle {
        PhoneNumberFormatStyle(countryCode: countryCode)
    }
}
