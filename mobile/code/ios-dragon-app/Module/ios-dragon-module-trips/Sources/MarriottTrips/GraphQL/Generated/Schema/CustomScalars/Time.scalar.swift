// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension TripsUXLGraph {
  /// A time provided in the format of HH:MM:SS (example: 12:01:30)
  typealias Time = String

}

extension TripsUXLGraph.Time {
    
    struct UXLParseStrategy: ParseStrategy {
        func parse(_ value: String) throws -> LocalTime {
            // Parse "HH:mm:ss" or "HH:mm" format
            let components = value.split(separator: ":")
            
            // Must have at least 2 components (hour and minute)
            guard components.count >= 2,
                  components[0].count == 2,
                  components[1].count == 2,
                  let hour = Int(components[0]),
                  let minute = Int(components[1]) else {
                throw LocalTime.ParseError.invalidFormat(value)
            }
            
            // Parse seconds if present, default to 0
            let second: Int
            if components.count >= 3 {
                guard components[2].count == 2,
                      let parsedSecond = Int(components[2]) else {
                    throw LocalTime.ParseError.invalidFormat(value)
                }
                second = parsedSecond
            } else {
                second = 0
            }
            
            return try LocalTime(hour: hour, minute: minute, second: second)
        }
    }
    
}

extension TripsUXLGraph.Time {
    
    func asLocalTime() throws -> LocalTime {
        return try LocalTime(self, strategy: UXLParseStrategy())
    }
    
}

// MARK: - UXL Conversion

extension LocalTime {
    /// Converts LocalTime to UXL GraphQL Time format (HH:mm:ss)
    func toUXL() -> TripsUXLGraph.Time {
        encode(using: .uxl.time)
    }
}
