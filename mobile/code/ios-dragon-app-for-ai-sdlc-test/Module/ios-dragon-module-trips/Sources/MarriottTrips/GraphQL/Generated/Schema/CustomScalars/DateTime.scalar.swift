// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension TripsUXLGraph {
  /// A datetime provided in the form of YYYY-MM-DDTHH:MM:SSZ (example: 2021-08-25T00:00:00Z)
  typealias DateTime = String

}

//extension Date {
//    
//    enum DateTimeParseError: Error, CustomStringConvertible {
//        /// The string wasn't in the expected ISO-8601 format.
//        case invalidFormat(String)
//        
//        var description: String {
//            switch self {
//            case .invalidFormat(let input):
//                return "Invalid DateTime string “\(input)”, expected ISO-8601 “YYYY-MM-DDThh:mm:ssZ”"
//            }
//        }
//    }
//    
//    private static var isoFormatter: ISO8601DateFormatter {
//        let formatter = ISO8601DateFormatter()
//        formatter.formatOptions = [
//            .withFullDate,
//            .withTime,
//            .withColonSeparatorInTime,
//            .withTimeZone
//        ]
//        return formatter
//    }
//    
//    init(dateTime: TripsUXLGraph.DateTime) throws {
//        if let date = Self.isoFormatter.date(from: dateTime) {
//            self = date
//        } else {
//            throw DateTimeParseError.invalidFormat(dateTime)
//        }
//    }
//    
//}

extension TripsUXLGraph.DateTime {
    
    func asDate() throws -> Date {
        let parseStrategy = UXLFormatStyle.dateTime.parseStrategy
        return try Date(self, strategy: parseStrategy)
    }
    
}

// MARK: - UXL Conversion

extension Date {
    /// Converts Date to UXL GraphQL DateTime format (yyyy-MM-dd'T'HH:mm:ss'Z')
    func toUXL() -> TripsUXLGraph.DateTime {
        self.formatted(.uxl.dateTime)
    }
}
