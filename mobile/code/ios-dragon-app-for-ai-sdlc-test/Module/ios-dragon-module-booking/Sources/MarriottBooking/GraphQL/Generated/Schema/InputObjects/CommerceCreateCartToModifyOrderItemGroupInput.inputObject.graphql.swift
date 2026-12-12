// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Details about the various products, quantity, guests, etc in the cart
  struct CommerceCreateCartToModifyOrderItemGroupInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      productId: GraphQLNullable<ID> = nil,
      redemptionTransactionId: GraphQLNullable<ID> = nil,
      addOns: GraphQLNullable<[CommerceCartAddOnsByRoomInput]> = nil,
      isApplyFnaWithTopOff: Bool,
      isFreeNightAwardRequired: Bool,
      isFullPointsRequired: Bool,
      isRemoveAllAddOns: GraphQLNullable<Bool> = nil,
      isRemoveAllNonRoomProductAddOns: GraphQLNullable<Bool> = nil,
      nonRoomProductAddOns: GraphQLNullable<[CommerceCartNonRoomProductAddOnsInput]> = nil,
      quantity: GraphQLNullable<Int32> = nil,
      indicators: GraphQLNullable<CommerceCreateCartItemGroupIndicatorInput> = nil,
      requestedRates: GraphQLNullable<[CommerceCartRequestedRatesInput]> = nil
    ) {
      __data = InputDict([
        "productId": productId,
        "redemptionTransactionId": redemptionTransactionId,
        "addOns": addOns,
        "isApplyFnaWithTopOff": isApplyFnaWithTopOff,
        "isFreeNightAwardRequired": isFreeNightAwardRequired,
        "isFullPointsRequired": isFullPointsRequired,
        "isRemoveAllAddOns": isRemoveAllAddOns,
        "isRemoveAllNonRoomProductAddOns": isRemoveAllNonRoomProductAddOns,
        "nonRoomProductAddOns": nonRoomProductAddOns,
        "quantity": quantity,
        "indicators": indicators,
        "requestedRates": requestedRates
      ])
    }

    /// Identifier for the product (offer) to be added to the cart if changing dates, rates, etc
    public var productId: GraphQLNullable<ID> {
      get { __data["productId"] }
      set { __data["productId"] = newValue }
    }

    /// Marriott Redemption Reservation Transaction Id required for modifying an existing points reservation
    public var redemptionTransactionId: GraphQLNullable<ID> {
      get { __data["redemptionTransactionId"] }
      set { __data["redemptionTransactionId"] = newValue }
    }

    /// Requested room add-ons when creating a cart or adding item
    public var addOns: GraphQLNullable<[CommerceCartAddOnsByRoomInput]> {
      get { __data["addOns"] }
      set { __data["addOns"] = newValue }
    }

    /// Free night award top off flag required by loyalty passed as an input by channel
    public var isApplyFnaWithTopOff: Bool {
      get { __data["isApplyFnaWithTopOff"] }
      set { __data["isApplyFnaWithTopOff"] = newValue }
    }

    /// Used to get matching certificates - required by loyalty passed as an input by channel
    public var isFreeNightAwardRequired: Bool {
      get { __data["isFreeNightAwardRequired"] }
      set { __data["isFreeNightAwardRequired"] = newValue }
    }

    /// Send value as true if full Points recommendations are required
    public var isFullPointsRequired: Bool {
      get { __data["isFullPointsRequired"] }
      set { __data["isFullPointsRequired"] = newValue }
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
    public var nonRoomProductAddOns: GraphQLNullable<[CommerceCartNonRoomProductAddOnsInput]> {
      get { __data["nonRoomProductAddOns"] }
      set { __data["nonRoomProductAddOns"] = newValue }
    }

    /// Total number of the given product being added to the cart
    public var quantity: GraphQLNullable<Int32> {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }

    /// Reservation related indicators
    public var indicators: GraphQLNullable<CommerceCreateCartItemGroupIndicatorInput> {
      get { __data["indicators"] }
      set { __data["indicators"] = newValue }
    }

    /// Rate overriding inputs
    public var requestedRates: GraphQLNullable<[CommerceCartRequestedRatesInput]> {
      get { __data["requestedRates"] }
      set { __data["requestedRates"] = newValue }
    }
  }

}