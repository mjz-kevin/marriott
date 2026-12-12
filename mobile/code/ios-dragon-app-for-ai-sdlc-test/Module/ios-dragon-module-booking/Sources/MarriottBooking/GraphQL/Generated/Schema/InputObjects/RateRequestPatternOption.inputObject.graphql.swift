// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Rate request pattern
  struct RateRequestPatternOption: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      startDate: GraphQLNullable<Date> = nil,
      type: GraphQLNullable<GraphQLEnum<RateRequestType>> = nil,
      value: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "startDate": startDate,
        "type": type,
        "value": value
      ])
    }

    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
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