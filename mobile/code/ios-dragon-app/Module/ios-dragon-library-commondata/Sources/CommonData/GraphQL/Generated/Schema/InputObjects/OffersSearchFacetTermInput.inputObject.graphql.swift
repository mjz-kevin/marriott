// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Offer search facet terms input type
  struct OffersSearchFacetTermInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<OffersSearchFacetType>> = nil,
      dimensions: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "type": type,
        "dimensions": dimensions
      ])
    }

    /// Facet term
    public var type: GraphQLNullable<GraphQLEnum<OffersSearchFacetType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Facet term dimensions/selections
    public var dimensions: GraphQLNullable<[String?]> {
      get { __data["dimensions"] }
      set { __data["dimensions"] = newValue }
    }
  }

}