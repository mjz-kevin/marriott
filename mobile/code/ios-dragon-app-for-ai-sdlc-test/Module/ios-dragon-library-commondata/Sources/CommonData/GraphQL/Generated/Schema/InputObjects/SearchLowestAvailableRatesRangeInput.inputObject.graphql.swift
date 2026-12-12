// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Property Search Facet Ranges Input Type
  struct SearchLowestAvailableRatesRangeInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesFacetType>> = nil,
      dynamicFacetType: GraphQLNullable<String> = nil,
      dimensions: GraphQLNullable<[String?]> = nil,
      endpoints: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "type": type,
        "dynamicFacetType": dynamicFacetType,
        "dimensions": dimensions,
        "endpoints": endpoints
      ])
    }

    /// Lowest Available Rates search facet
    public var type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesFacetType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Type of dynamic facet
    public var dynamicFacetType: GraphQLNullable<String> {
      get { __data["dynamicFacetType"] }
      set { __data["dynamicFacetType"] = newValue }
    }

    /// Facet range dimensions/selections
    public var dimensions: GraphQLNullable<[String?]> {
      get { __data["dimensions"] }
      set { __data["dimensions"] = newValue }
    }

    /// Facet range endpoints
    public var endpoints: GraphQLNullable<[String?]> {
      get { __data["endpoints"] }
      set { __data["endpoints"] = newValue }
    }
  }

}