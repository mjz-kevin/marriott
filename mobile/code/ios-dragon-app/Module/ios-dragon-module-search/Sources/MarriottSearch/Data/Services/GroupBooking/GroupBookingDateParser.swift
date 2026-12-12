//
//  GroupBookingDateParser.swift
//  MarriottSearch
//

import Foundation
import UXL

enum GroupBookingDateParser {
    /// Reslink APIs often return ISO-8601 datetimes while `ShopUXLGraph.DateScalar.date` only handles `yyyy-MM-dd`.
    static func foundationDate(from graphQLDate: ShopUXLGraph.Date?) -> Date? {
        guard let graphQLDate else { return nil }
        return foundationDate(from: graphQLDate.value)
    }

    static func foundationDate(from rawValue: String) -> Date? {
        let isoWithFractionalSeconds = ISO8601DateFormatter()
        isoWithFractionalSeconds.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        if let parsed = isoWithFractionalSeconds.date(from: rawValue) {
            return parsed
        }

        let isoDateTime = ISO8601DateFormatter()
        isoDateTime.formatOptions = [.withInternetDateTime]
        if let parsed = isoDateTime.date(from: rawValue) {
            return parsed
        }

        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = TimeZone(secondsFromGMT: 0)
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.date(from: rawValue)
    }
}
