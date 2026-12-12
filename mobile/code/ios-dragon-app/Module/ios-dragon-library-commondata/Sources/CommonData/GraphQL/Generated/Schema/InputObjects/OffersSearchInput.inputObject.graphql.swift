// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Offer search input type
  struct OffersSearchInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      queries: [IdValues],
      offertype: GraphQLNullable<[GraphQLEnum<OfferType>?]> = nil,
      facets: GraphQLNullable<OffersSearchFacetInput> = nil
    ) {
      __data = InputDict([
        "queries": queries,
        "offertype": offertype,
        "facets": facets
      ])
    }

    /// Offer Search parameters
    public var queries: [IdValues] {
      get { __data["queries"] }
      set { __data["queries"] = newValue }
    }

    /// id : offer-type, values is array of objects represented by OfferType enum
    public var offertype: GraphQLNullable<[GraphQLEnum<OfferType>?]> {
      get { __data["offertype"] }
      set { __data["offertype"] = newValue }
    }

    /// The facets which needs to be requested
    public var facets: GraphQLNullable<OffersSearchFacetInput> {
      get { __data["facets"] }
      set { __data["facets"] = newValue }
    }
  }

}