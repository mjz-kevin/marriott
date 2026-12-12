//
//  TrackingAmount.swift
//  Common
//

import Foundation

extension Double {
    /// Converts a monetary amount to an `NSDecimalNumber` suitable for tracking attributes.
    /// Avoids IEEE-754 artifacts when values are serialized as JSON numbers.
    public func asTrackingDecimalAmount() -> NSDecimalNumber {
        let rounded = NSDecimalNumber(value: self).rounding(
            accordingToBehavior: NSDecimalNumberHandler(
                roundingMode: .plain,
                scale: 2,
                raiseOnExactness: false,
                raiseOnOverflow: false,
                raiseOnUnderflow: false,
                raiseOnDivideByZero: false
            )
        )
        return NSDecimalNumber(string: rounded.stringValue)
    }
}

extension Optional where Wrapped == Double {
    public func asTrackingDecimalAmount() -> NSDecimalNumber? {
        map { $0.asTrackingDecimalAmount() }
    }
}
