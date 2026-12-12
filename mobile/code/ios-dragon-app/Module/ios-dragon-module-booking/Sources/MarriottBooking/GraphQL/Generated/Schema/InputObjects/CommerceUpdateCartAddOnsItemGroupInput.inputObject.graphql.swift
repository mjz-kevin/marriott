// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct CommerceUpdateCartAddOnsItemGroupInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartLineItemGroupId: ID,
      confirmationNumber: GraphQLNullable<ID> = nil,
      itemAddOns: [CommerceUpdateCartAddOnsItemInput],
      redemptionTransactionId: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "cartLineItemGroupId": cartLineItemGroupId,
        "confirmationNumber": confirmationNumber,
        "itemAddOns": itemAddOns,
        "redemptionTransactionId": redemptionTransactionId
      ])
    }

    @available(*, deprecated, message: "Arguments 'isFreeNightAwardRequired, isApplyFnaWithTopOff' are deprecated.")
    public init(
      cartLineItemGroupId: ID,
      confirmationNumber: GraphQLNullable<ID> = nil,
      itemAddOns: [CommerceUpdateCartAddOnsItemInput],
      redemptionTransactionId: GraphQLNullable<String> = nil,
      isFreeNightAwardRequired: GraphQLNullable<Bool> = nil,
      isApplyFnaWithTopOff: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "cartLineItemGroupId": cartLineItemGroupId,
        "confirmationNumber": confirmationNumber,
        "itemAddOns": itemAddOns,
        "redemptionTransactionId": redemptionTransactionId,
        "isFreeNightAwardRequired": isFreeNightAwardRequired,
        "isApplyFnaWithTopOff": isApplyFnaWithTopOff
      ])
    }

    /// Group line item id for the line item group to be
    public var cartLineItemGroupId: ID {
      get { __data["cartLineItemGroupId"] }
      set { __data["cartLineItemGroupId"] = newValue }
    }

    /// Marriott Reservation confirmation number
    public var confirmationNumber: GraphQLNullable<ID> {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Combination of inputs for special request codes i.e. hotel room add-ons and non hotel room products or offers
    public var itemAddOns: [CommerceUpdateCartAddOnsItemInput] {
      get { __data["itemAddOns"] }
      set { __data["itemAddOns"] = newValue }
    }

    /// Marriott Redemption Reservation Transaction Id required when modifying an existing reservation
    public var redemptionTransactionId: GraphQLNullable<String> {
      get { __data["redemptionTransactionId"] }
      set { __data["redemptionTransactionId"] = newValue }
    }

    /// If the existing cart has awards//topOff attached, pass the below as true to retain them. For eapi fork only.
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var isFreeNightAwardRequired: GraphQLNullable<Bool> {
      get { __data["isFreeNightAwardRequired"] }
      set { __data["isFreeNightAwardRequired"] = newValue }
    }

    /// If the existing cart has awards attached, pass the below as true to retain them. For eapi fork only.
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var isApplyFnaWithTopOff: GraphQLNullable<Bool> {
      get { __data["isApplyFnaWithTopOff"] }
      set { __data["isApplyFnaWithTopOff"] = newValue }
    }
  }

}