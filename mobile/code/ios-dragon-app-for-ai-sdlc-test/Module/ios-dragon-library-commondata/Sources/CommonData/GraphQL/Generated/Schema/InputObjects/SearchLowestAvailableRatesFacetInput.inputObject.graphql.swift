// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Lowest Available Rates Search Facet Input Type
  struct SearchLowestAvailableRatesFacetInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      terms: GraphQLNullable<[SearchLowestAvailableRatesFacetTermInput?]> = nil,
      ranges: GraphQLNullable<[SearchLowestAvailableRatesRangeInput?]> = nil
    ) {
      __data = InputDict([
        "terms": terms,
        "ranges": ranges
      ])
    }

    public var terms: GraphQLNullable<[SearchLowestAvailableRatesFacetTermInput?]> {
      get { __data["terms"] }
      set { __data["terms"] = newValue }
    }

    public var ranges: GraphQLNullable<[SearchLowestAvailableRatesRangeInput?]> {
      get { __data["ranges"] }
      set { __data["ranges"] = newValue }
    }
  }

}