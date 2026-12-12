// @generated
// This file was automatically generated and can be edited to
// implement advanced custom scalar functionality.
//
// Any changes to this file will not be overwritten by future
// code generation execution.

@_spi(Internal) @_spi(Execution) import ApolloAPI

public extension UXLGraph {
  /// A scalar type representing JSON objects
  struct JSON: CustomScalarType, Hashable {
    public static func == (lhs: UXLGraph.JSON, rhs: UXLGraph.JSON) -> Bool {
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
