// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The inputs to update non room product add-ons or offers
  struct CommerceCartNonRoomProductAddOnsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      nonRoomProductType: GraphQLEnum<CommerceNrpAddOnType>,
      ordinal: Int32,
      quantity: Int32
    ) {
      __data = InputDict([
        "id": id,
        "nonRoomProductType": nonRoomProductType,
        "ordinal": ordinal,
        "quantity": quantity
      ])
    }

    /// Product or Offer Id for the non-room product add-on or offer
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Type of non room product or offer
    public var nonRoomProductType: GraphQLEnum<CommerceNrpAddOnType> {
      get { __data["nonRoomProductType"] }
      set { __data["nonRoomProductType"] = newValue }
    }

    /// Ordinal or room number or  to which this request code needs to be associated with
    public var ordinal: Int32 {
      get { __data["ordinal"] }
      set { __data["ordinal"] = newValue }
    }

    /// Number of quantity
    public var quantity: Int32 {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }
  }

}