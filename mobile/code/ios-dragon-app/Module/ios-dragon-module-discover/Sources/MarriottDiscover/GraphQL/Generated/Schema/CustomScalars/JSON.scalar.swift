// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Internal) @_spi(Execution) import ApolloAPI

public extension DiscoverUXLGraph {
  /// The `JSON` scalar type represents JSON values as specified by [ECMA-404](http://www.ecma-international.org/publications/files/ECMA-ST/ECMA-404.pdf).
    // Do not change this file
    struct JSON: CustomScalarType, Hashable {
         
         public static func == (lhs: DiscoverUXLGraph.JSON, rhs: DiscoverUXLGraph.JSON) -> Bool {
             lhs.hashValue == rhs.hashValue
         }
         
         public var hashValue: Int {
             value.hashValue
         }
         
         public let value: JSONValue
         
         public init(_jsonValue value: JSONValue) throws {
             self.value = value
         }
       
         public var _jsonValue: JSONValue {
             value
         }
     }
}
