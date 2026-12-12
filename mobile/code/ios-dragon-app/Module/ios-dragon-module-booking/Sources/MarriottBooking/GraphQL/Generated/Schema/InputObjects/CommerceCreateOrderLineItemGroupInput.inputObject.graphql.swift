// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Additional inputs for cart line item groups
  struct CommerceCreateOrderLineItemGroupInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartLineItemGroupId: GraphQLNullable<ID> = nil,
      cartLineItems: [CommerceCreateOrderLineItemInput],
      isPurchasePoints: GraphQLNullable<Bool> = nil,
      pointsToPurchase: GraphQLNullable<BigInt> = nil
    ) {
      __data = InputDict([
        "cartLineItemGroupId": cartLineItemGroupId,
        "cartLineItems": cartLineItems,
        "isPurchasePoints": isPurchasePoints,
        "pointsToPurchase": pointsToPurchase
      ])
    }

    @available(*, deprecated, message: "Argument 'isDeductPoints' is deprecated.")
    public init(
      cartLineItemGroupId: GraphQLNullable<ID> = nil,
      cartLineItems: [CommerceCreateOrderLineItemInput],
      isDeductPoints: GraphQLNullable<Bool> = nil,
      isPurchasePoints: GraphQLNullable<Bool> = nil,
      pointsToPurchase: GraphQLNullable<BigInt> = nil
    ) {
      __data = InputDict([
        "cartLineItemGroupId": cartLineItemGroupId,
        "cartLineItems": cartLineItems,
        "isDeductPoints": isDeductPoints,
        "isPurchasePoints": isPurchasePoints,
        "pointsToPurchase": pointsToPurchase
      ])
    }

    /// The cart line item group id to which the cart line item belongs
    public var cartLineItemGroupId: GraphQLNullable<ID> {
      get { __data["cartLineItemGroupId"] }
      set { __data["cartLineItemGroupId"] = newValue }
    }

    /// Additional inputs for cart line items
    public var cartLineItems: [CommerceCreateOrderLineItemInput] {
      get { __data["cartLineItems"] }
      set { __data["cartLineItems"] = newValue }
    }

    /// Whether to deduct points for a redemption order
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var isDeductPoints: GraphQLNullable<Bool> {
      get { __data["isDeductPoints"] }
      set { __data["isDeductPoints"] = newValue }
    }

    /// Whether to purchase points before creating the order
    public var isPurchasePoints: GraphQLNullable<Bool> {
      get { __data["isPurchasePoints"] }
      set { __data["isPurchasePoints"] = newValue }
    }

    /// How many points to be purchased
    public var pointsToPurchase: GraphQLNullable<BigInt> {
      get { __data["pointsToPurchase"] }
      set { __data["pointsToPurchase"] = newValue }
    }
  }

}