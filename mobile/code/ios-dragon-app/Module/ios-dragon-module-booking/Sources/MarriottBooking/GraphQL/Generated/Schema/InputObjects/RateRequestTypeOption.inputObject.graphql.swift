// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Rate request type & value
  struct RateRequestTypeOption: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<RateRequestType>> = nil,
      value: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "type": type,
        "value": value
      ])
    }

    /// Rate request type
    public var type: GraphQLNullable<GraphQLEnum<RateRequestType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Any type associated value, if any
    public var value: GraphQLNullable<String> {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}