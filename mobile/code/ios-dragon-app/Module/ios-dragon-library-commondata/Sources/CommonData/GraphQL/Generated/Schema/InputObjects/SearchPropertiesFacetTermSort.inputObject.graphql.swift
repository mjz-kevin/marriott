// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Sort options for search facet buckets
  struct SearchPropertiesFacetTermSort: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      direction: GraphQLNullable<GraphQLEnum<SortDirection>> = nil,
      type: GraphQLNullable<GraphQLEnum<SearchPropertiesFacetTermSortType>> = nil
    ) {
      __data = InputDict([
        "direction": direction,
        "type": type
      ])
    }

    /// Sort direction
    public var direction: GraphQLNullable<GraphQLEnum<SortDirection>> {
      get { __data["direction"] }
      set { __data["direction"] = newValue }
    }

    /// Bucket sort type
    public var type: GraphQLNullable<GraphQLEnum<SearchPropertiesFacetTermSortType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }
  }

}