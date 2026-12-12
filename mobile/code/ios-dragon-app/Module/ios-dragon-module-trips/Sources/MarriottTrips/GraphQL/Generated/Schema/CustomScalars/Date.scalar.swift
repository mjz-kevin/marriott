// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension TripsUXLGraph {
  /// A date in the form of YYYY-MM-DD (example: 2023-01-01)
  typealias Date = String

}

extension TripsUXLGraph.Date {
    
    func asLocalDate() throws -> LocalDate {
        let parseStrategy = UXLFormatStyle.date.parseStrategy
        let date = try Date(self, strategy: parseStrategy)
        // Using gmt as timezone to ensure the parsed date string matches the LocalDate components exactly
        return LocalDate(from: date, timeZone: .gmt)
    }
    
}

// MARK: - UXL Conversion

extension LocalDate {
    /// Converts LocalDate to UXL GraphQL Date format (yyyy-MM-dd)
    func toUXL() -> TripsUXLGraph.Date {
        encode(using: .uxl.date)
    }
}
