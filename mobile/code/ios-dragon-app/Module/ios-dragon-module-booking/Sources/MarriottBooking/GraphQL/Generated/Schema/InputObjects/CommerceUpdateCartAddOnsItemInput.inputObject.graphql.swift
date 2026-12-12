// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Combination of inputs for special request codes i.e. hotel room add-ons and non hotel room products or offers
  struct CommerceUpdateCartAddOnsItemInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartLineItemId: ID,
      addOns: GraphQLNullable<[CommerceCartAddOnsInput]> = nil,
      isRemoveAllAddOns: GraphQLNullable<Bool> = nil,
      isRemoveAllNonRoomProductAddOns: GraphQLNullable<Bool> = nil,
      nonRoomProductAddOns: GraphQLNullable<[CommerceUpdateCartNrpAddOnsInput]> = nil
    ) {
      __data = InputDict([
        "cartLineItemId": cartLineItemId,
        "addOns": addOns,
        "isRemoveAllAddOns": isRemoveAllAddOns,
        "isRemoveAllNonRoomProductAddOns": isRemoveAllNonRoomProductAddOns,
        "nonRoomProductAddOns": nonRoomProductAddOns
      ])
    }

    /// Identifier of the cart line item
    public var cartLineItemId: ID {
      get { __data["cartLineItemId"] }
      set { __data["cartLineItemId"] = newValue }
    }

    /// Requested add-ons for DSP and Marsha properties, plus, only non-guaranteed ones for ACRS properties
    public var addOns: GraphQLNullable<[CommerceCartAddOnsInput]> {
      get { __data["addOns"] }
      set { __data["addOns"] = newValue }
    }

    /// Indicates all SRCs should be removed, "addOns" field will be ignored
    public var isRemoveAllAddOns: GraphQLNullable<Bool> {
      get { __data["isRemoveAllAddOns"] }
      set { __data["isRemoveAllAddOns"] = newValue }
    }

    /// Indicates all non-room product add-ons should be removed, "addOns" field will be ignored
    public var isRemoveAllNonRoomProductAddOns: GraphQLNullable<Bool> {
      get { __data["isRemoveAllNonRoomProductAddOns"] }
      set { __data["isRemoveAllNonRoomProductAddOns"] = newValue }
    }

    /// Non room product add-ons for ACRS properties
    public var nonRoomProductAddOns: GraphQLNullable<[CommerceUpdateCartNrpAddOnsInput]> {
      get { __data["nonRoomProductAddOns"] }
      set { __data["nonRoomProductAddOns"] = newValue }
    }
  }

}