// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

import ApolloAPI
import Foundation

public extension BookingUXLGraph {
  /// A date in the form of YYYY-MM-DD (example: 2023-01-01)
  typealias Date = String

}

extension BookingUXLGraph.Date {
    // Convert GraphQL Date string to Swift Date
    var toSwiftDate: Date? {
        let iso = ISO8601DateFormatter()
        iso.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        if let d = iso.date(from: self) { return d }

        let isoDateWithTZ = ISO8601DateFormatter()
        isoDateWithTZ.formatOptions = [.withFullDate, .withTimeZone]
        if let d = isoDateWithTZ.date(from: self) { return d }

        let isoDateOnly = ISO8601DateFormatter()
        isoDateOnly.formatOptions = [.withFullDate]
        isoDateOnly.timeZone = .utc
        return isoDateOnly.date(from: self)
    }

    public init(date: Foundation.Date) {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        self.init(formatter.string(from: date))
    }
}
