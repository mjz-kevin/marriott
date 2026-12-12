// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search by property Ids
  struct SearchLowestAvailableRatesByPropertyIdsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      ids: [ID],
      options: SearchLowestAvailableRatesOptionsInput,
      promote: GraphQLNullable<SearchPromote> = nil,
      facets: GraphQLNullable<SearchLowestAvailableRatesFacetInput> = nil
    ) {
      __data = InputDict([
        "ids": ids,
        "options": options,
        "promote": promote,
        "facets": facets
      ])
    }

    /// Property identifiers
    public var ids: [ID] {
      get { __data["ids"] }
      set { __data["ids"] = newValue }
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
    public var facets: GraphQLNullable<SearchLowestAvailableRatesFacetInput> {
      get { __data["facets"] }
      set { __data["facets"] = newValue }
    }
  }

}