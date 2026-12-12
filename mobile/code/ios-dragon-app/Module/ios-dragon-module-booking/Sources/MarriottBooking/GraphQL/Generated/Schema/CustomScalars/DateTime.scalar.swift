// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

import ApolloAPI
import Foundation

public extension BookingUXLGraph {
  /// A datetime provided in the form of YYYY-MM-DDTHH:MM:SSZ (example: 2021-08-25T00:00:00Z)
  typealias DateTime = String

}

public extension BookingUXLGraph.DateTime {
    var date: Date? {
        let formatter = ISO8601DateFormatter()
        return formatter.date(from: self)
    }
}
