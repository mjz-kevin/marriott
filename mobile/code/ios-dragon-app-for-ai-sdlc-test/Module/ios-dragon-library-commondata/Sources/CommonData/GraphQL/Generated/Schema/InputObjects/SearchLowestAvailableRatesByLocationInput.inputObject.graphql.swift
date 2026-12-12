// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search by location
  /// example:
  ///  "facets": {
  ///     "terms": [
  ///       {
  ///         "type": "COUNTRIES",
  ///         "dimensions": [
  ///           "GE"
  ///         ]
  ///       }
  ///     ]
  ///   }
  struct SearchLowestAvailableRatesByLocationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      options: SearchLowestAvailableRatesOptionsInput,
      promote: GraphQLNullable<SearchPromote> = nil,
      facets: SearchLowestAvailableRatesFacetInput,
      sooOptions: GraphQLNullable<SearchLowestAvailableRatesSooOptionsInput> = nil
    ) {
      __data = InputDict([
        "options": options,
        "promote": promote,
        "facets": facets,
        "sooOptions": sooOptions
      ])
    }

    /// Search options
    public var options: SearchLowestAvailableRatesOptionsInput {
      get { __data["options"] }
      set { __data["options"] = newValue }
    }

    /// Types to promote (brands, etc.)
    public var promote: GraphQLNullable<SearchPromote> {
      get { __data["promote"] }
      set { __data["promote"] = newValue }
    }

    /// Search facets
    public var facets: SearchLowestAvailableRatesFacetInput {
      get { __data["facets"] }
      set { __data["facets"] = newValue }
    }

    /// SOO Request Options- works in combination with sort=recommended
    public var sooOptions: GraphQLNullable<SearchLowestAvailableRatesSooOptionsInput> {
      get { __data["sooOptions"] }
      set { __data["sooOptions"] = newValue }
    }
  }

}