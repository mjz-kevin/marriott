// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Order in which the lowest available rates should be returned
  struct SearchLowestAvailableRatesSortOrder: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      field: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSortField>> = nil,
      direction: GraphQLNullable<GraphQLEnum<SortDirection>> = nil
    ) {
      __data = InputDict([
        "field": field,
        "direction": direction
      ])
    }

    /// Lowest available rates sort types
    public var field: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSortField>> {
      get { __data["field"] }
      set { __data["field"] = newValue }
    }

    /// Sort direction
    public var direction: GraphQLNullable<GraphQLEnum<SortDirection>> {
      get { __data["direction"] }
      set { __data["direction"] = newValue }
    }
  }

}