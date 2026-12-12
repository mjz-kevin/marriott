//
//  CheckInHotelTimeZone.swift
//  MarriottTrips
//

import Foundation

/// Resolves hotel timezone for check-in using IANA identifiers only.
/// Does not use API `gmtOffset`, which can be inaccurate (e.g. Shanghai returning GMT+7).
enum CheckInHotelTimeZone {
    static func isValidIANA(_ name: String) -> Bool {
        name.contains("/") && !name.uppercased().hasPrefix("GMT")
    }

    static func timeZone(from name: String?) -> TimeZone? {
        guard let name, isValidIANA(name) else { return nil }
        return TimeZone(identifier: name)
    }

    /// Global App runtime order: order IANA → bundled stub IANA → device local.
    static func resolve(orderTimeZoneName: String?, bundledTimeZoneName: String?) -> TimeZone {
        timeZone(from: orderTimeZoneName)
            ?? timeZone(from: bundledTimeZoneName)
            ?? .current
    }
}
