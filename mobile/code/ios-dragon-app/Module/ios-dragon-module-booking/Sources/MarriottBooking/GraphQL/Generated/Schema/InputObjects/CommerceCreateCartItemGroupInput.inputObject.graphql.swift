// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Details about the various products, quantity, guests, etc in the cart
  struct CommerceCreateCartItemGroupInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      productId: ID,
      redemptionTransactionId: GraphQLNullable<String> = nil,
      additionalAttributes: GraphQLNullable<[CommerceCartAdditionalAttributeInput?]> = nil,
      addOns: GraphQLNullable<[CommerceCartAddOnsByRoomInput]> = nil,
      confirmationNumber: GraphQLNullable<String> = nil,
      isApplyFnaWithTopOff: GraphQLNullable<Bool> = nil,
      isFreeNightAwardRequired: GraphQLNullable<Bool> = nil,
      isFullPointsRequired: Bool,
      nonRoomProductAddOns: GraphQLNullable<[CommerceCartNonRoomProductAddOnsInput]> = nil,
      quantity: GraphQLNullable<Int32> = nil,
      indicators: GraphQLNullable<CommerceCreateCartItemGroupIndicatorInput> = nil,
      requestedRates: GraphQLNullable<[CommerceCartRequestedRatesInput]> = nil
    ) {
      __data = InputDict([
        "productId": productId,
        "redemptionTransactionId": redemptionTransactionId,
        "additionalAttributes": additionalAttributes,
        "addOns": addOns,
        "confirmationNumber": confirmationNumber,
        "isApplyFnaWithTopOff": isApplyFnaWithTopOff,
        "isFreeNightAwardRequired": isFreeNightAwardRequired,
        "isFullPointsRequired": isFullPointsRequired,
        "nonRoomProductAddOns": nonRoomProductAddOns,
        "quantity": quantity,
        "indicators": indicators,
        "requestedRates": requestedRates
      ])
    }

    /// Identifier for the product (offer) to be added to the cart
    public var productId: ID {
      get { __data["productId"] }
      set { __data["productId"] = newValue }
    }

    /// Marriott Redemption Reservation Transaction Id required for modifying an existing points reservation
    public var redemptionTransactionId: GraphQLNullable<String> {
      get { __data["redemptionTransactionId"] }
      set { __data["redemptionTransactionId"] = newValue }
    }

    /// Some of the additional attributes being passed in for cart as a key value pair
    public var additionalAttributes: GraphQLNullable<[CommerceCartAdditionalAttributeInput?]> {
      get { __data["additionalAttributes"] }
      set { __data["additionalAttributes"] = newValue }
    }

    /// Requested room add-ons when creating a cart or adding item
    public var addOns: GraphQLNullable<[CommerceCartAddOnsByRoomInput]> {
      get { __data["addOns"] }
      set { __data["addOns"] = newValue }
    }

    /// Order line item confirmation/reservation number
    public var confirmationNumber: GraphQLNullable<String> {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Free night award top off flag required by loyalty passed as an input by channel
    public var isApplyFnaWithTopOff: GraphQLNullable<Bool> {
      get { __data["isApplyFnaWithTopOff"] }
      set { __data["isApplyFnaWithTopOff"] = newValue }
    }

    /// Used to get matching certificates - required by loyalty passed as an input by channel
    public var isFreeNightAwardRequired: GraphQLNullable<Bool> {
      get { __data["isFreeNightAwardRequired"] }
      set { __data["isFreeNightAwardRequired"] = newValue }
    }

    /// Send value as true if full Points recommendations are required
    public var isFullPointsRequired: Bool {
      get { __data["isFullPointsRequired"] }
      set { __data["isFullPointsRequired"] = newValue }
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