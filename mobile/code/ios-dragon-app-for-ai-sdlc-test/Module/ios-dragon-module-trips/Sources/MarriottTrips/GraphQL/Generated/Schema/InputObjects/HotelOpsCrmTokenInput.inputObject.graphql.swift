// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Input to retrieving CRM token
  struct HotelOpsCrmTokenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<HotelOpsCrmType>> = nil,
      discardAllTokens: GraphQLNullable<Bool> = nil,
      altCustomerId: ID,
      propertyCode: String,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "type": type,
        "discardAllTokens": discardAllTokens,
        "altCustomerId": altCustomerId,
        "propertyCode": propertyCode,
        "source": source
      ])
    }

    /// The Type of CRM System generating the token.
    public var type: GraphQLNullable<GraphQLEnum<HotelOpsCrmType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Indicator to discard all previous notes or tokens.
    public var discardAllTokens: GraphQLNullable<Bool> {
      get { __data["discardAllTokens"] }
      set { __data["discardAllTokens"] = newValue }
    }

    /// The unique identifier of the customer.
    public var altCustomerId: ID {
      get { __data["altCustomerId"] }
      set { __data["altCustomerId"] = newValue }
    }

    /// Unique code assigned to the property
    public var propertyCode: String {
      get { __data["propertyCode"] }
      set { __data["propertyCode"] = newValue }
    }

    /// Source from where the request is received
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}