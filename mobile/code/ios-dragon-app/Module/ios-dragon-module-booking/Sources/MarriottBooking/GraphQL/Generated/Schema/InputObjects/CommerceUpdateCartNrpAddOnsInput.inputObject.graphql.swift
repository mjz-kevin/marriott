// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The inputs to update non room product add-ons or offers
  struct CommerceUpdateCartNrpAddOnsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      nonRoomProductType: GraphQLEnum<CommerceNrpAddOnType>,
      quantity: Int32,
      roomNumber: GraphQLNullable<Int32> = nil
    ) {
      __data = InputDict([
        "id": id,
        "nonRoomProductType": nonRoomProductType,
        "quantity": quantity,
        "roomNumber": roomNumber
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

    /// Number of quantity
    public var quantity: Int32 {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }

    /// Marriott Reservation room number
    public var roomNumber: GraphQLNullable<Int32> {
      get { __data["roomNumber"] }
      set { __data["roomNumber"] = newValue }
    }
  }

}