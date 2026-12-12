// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Execution) @_spi(Internal) import ApolloAPI
import Foundation

public extension ShopUXLGraph {
    
    // Best for: Display-only values, IDs, or when you don't need math operations
//    typealias BigInt = BigIntScalar
    
    // Int64 can handle values up to 9,223,372,036,854,775,807
    typealias BigInt = Int
    
    // Use the custom scalar
    // typealias BigInt = BigIntScalar
    
    

    // OPTION 3: Custom scalar with multiple representations
    struct BigIntScalar: CustomScalarType, Hashable {
        public let stringValue: String

        
        
        public init(_ value: String) {
            self.stringValue = value
        }
        
        public init(_ value: Int64) {
            self.stringValue = String(value)
        }
        
        // MARK: - CustomScalarType
        public init(_jsonValue value: JSONValue) throws {
            if let string = value as? String {
                self.init(string)
            } else if let number = value as? Int64 {
                self.init(number)
            } else if let number = value as? Int {
                self.init(Int64(number))
            } else {
                throw JSONDecodingError.couldNotConvert(value: value, to: String.self)
            }
        }
        
        public var _jsonValue: JSONValue {
            return stringValue
        }
        
        // MARK: - Convenience accessors
        public var int64Value: Int64? {
            return Int64(stringValue)
        }
        
        public var intValue: Int? {
            return Int(stringValue)
        }
        
        public var doubleValue: Double? {
            return Double(stringValue)
        }
    }
    
}


