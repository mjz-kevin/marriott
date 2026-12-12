// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Offer search facet input type
  struct OffersSearchFacetInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      terms: GraphQLNullable<[OffersSearchFacetTermInput?]> = nil
    ) {
      __data = InputDict([
        "terms": terms
      ])
    }

    public var terms: GraphQLNullable<[OffersSearchFacetTermInput?]> {
      get { __data["terms"] }
      set { __data["terms"] = newValue }
    }
  }

}