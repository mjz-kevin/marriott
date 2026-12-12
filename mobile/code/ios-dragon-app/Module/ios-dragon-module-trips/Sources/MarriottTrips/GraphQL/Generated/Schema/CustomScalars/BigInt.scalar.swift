// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension TripsUXLGraph {
  /// A big integer value
  typealias BigInt = String

}

extension TripsUXLGraph.BigInt {
    
    enum ParseError: Error {
        case invalidInteger(String)
    }
    
    func asInt() throws -> Int {
        guard let value = Int(self) else {
            throw ParseError.invalidInteger(self)
        }
        return value
    }
    
}
