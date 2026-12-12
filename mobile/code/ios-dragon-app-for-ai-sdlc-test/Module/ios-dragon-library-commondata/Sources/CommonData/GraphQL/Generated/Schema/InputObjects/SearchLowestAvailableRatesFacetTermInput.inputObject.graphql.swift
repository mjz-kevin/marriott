// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Lowest Available Rates Search Facet Terms Input Type
  struct SearchLowestAvailableRatesFacetTermInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesFacetType>> = nil,
      dynamicFacetType: GraphQLNullable<String> = nil,
      dimensions: GraphQLNullable<[String?]> = nil,
      sort: GraphQLNullable<SearchPropertiesFacetTermSort> = nil
    ) {
      __data = InputDict([
        "type": type,
        "dynamicFacetType": dynamicFacetType,
        "dimensions": dimensions,
        "sort": sort
      ])
    }

    /// Facet term
    public var type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesFacetType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Type of dynamic facet
    public var dynamicFacetType: GraphQLNullable<String> {
      get { __data["dynamicFacetType"] }
      set { __data["dynamicFacetType"] = newValue }
    }

    /// Facet term dimensions/selections
    public var dimensions: GraphQLNullable<[String?]> {
      get { __data["dimensions"] }
      set { __data["dimensions"] = newValue }
    }

    /// Facet term sort type and direction
    public var sort: GraphQLNullable<SearchPropertiesFacetTermSort> {
      get { __data["sort"] }
      set { __data["sort"] = newValue }
    }
  }

}