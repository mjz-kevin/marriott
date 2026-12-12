// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Additional inputs for cart line items
  struct CommerceCreateOrderLineItemInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartLineItemId: ID,
      guestsIds: GraphQLNullable<[String]> = nil,
      arrivalInfo: GraphQLNullable<[CommerceCreateOrderLineItemArrivalDepartureInput]> = nil,
      isAcceptedTermsAndConditions: GraphQLNullable<Bool> = nil,
      paymentMethods: [CommerceOrderPaymentMethodInput]
    ) {
      __data = InputDict([
        "cartLineItemId": cartLineItemId,
        "guestsIds": guestsIds,
        "arrivalInfo": arrivalInfo,
        "isAcceptedTermsAndConditions": isAcceptedTermsAndConditions,
        "paymentMethods": paymentMethods
      ])
    }

    @available(*, deprecated, message: "Argument 'certificateIds' is deprecated.")
    public init(
      cartLineItemId: ID,
      certificateIds: GraphQLNullable<[String]> = nil,
      guestsIds: GraphQLNullable<[String]> = nil,
      arrivalInfo: GraphQLNullable<[CommerceCreateOrderLineItemArrivalDepartureInput]> = nil,
      isAcceptedTermsAndConditions: GraphQLNullable<Bool> = nil,
      paymentMethods: [CommerceOrderPaymentMethodInput]
    ) {
      __data = InputDict([
        "cartLineItemId": cartLineItemId,
        "certificateIds": certificateIds,
        "guestsIds": guestsIds,
        "arrivalInfo": arrivalInfo,
        "isAcceptedTermsAndConditions": isAcceptedTermsAndConditions,
        "paymentMethods": paymentMethods
      ])
    }

    /// The cart line item id to which the guest list needs to be associated
    public var cartLineItemId: ID {
      get { __data["cartLineItemId"] }
      set { __data["cartLineItemId"] = newValue }
    }

    /// Free night awards to be applied to the order line item
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var certificateIds: GraphQLNullable<[String]> {
      get { __data["certificateIds"] }
      set { __data["certificateIds"] = newValue }
    }

    /// Guests to be associated with the line item
    public var guestsIds: GraphQLNullable<[String]> {
      get { __data["guestsIds"] }
      set { __data["guestsIds"] = newValue }
    }

    /// Information about when the guest is estimated to check-in to the property. Note: this will be applied to the first Guest ID only.
    public var arrivalInfo: GraphQLNullable<[CommerceCreateOrderLineItemArrivalDepartureInput]> {
      get { __data["arrivalInfo"] }
      set { __data["arrivalInfo"] = newValue }
    }

    /// Whether the customer accepted the terms and conditions
    public var isAcceptedTermsAndConditions: GraphQLNullable<Bool> {
      get { __data["isAcceptedTermsAndConditions"] }
      set { __data["isAcceptedTermsAndConditions"] = newValue }
    }

    /// Payment method(s) used for the order
    public var paymentMethods: [CommerceOrderPaymentMethodInput] {
      get { __data["paymentMethods"] }
      set { __data["paymentMethods"] = newValue }
    }
  }

}