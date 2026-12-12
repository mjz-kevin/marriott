// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Parameters to be updated in an existing trip, one of cartId, paymentId or guestsInfo is mandatory for update order request
  struct CommerceUpdateOrderLineItemInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartId: GraphQLNullable<ID> = nil,
      paymentTrackingId: GraphQLNullable<String> = nil,
      deviceTrackingToken: GraphQLNullable<String> = nil,
      propertyId: String,
      addOns: GraphQLNullable<[CommerceUpdateOrderLineItemAddOnsInput]> = nil,
      agent: GraphQLNullable<CommerceOrderAgentInput> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceUpdateOrderLineItemClarescoTravelAgentInput> = nil,
      comments: GraphQLNullable<[CommerceOrderCommentInput]> = nil,
      confirmationNumber: String,
      externalConfirmationNumber: GraphQLNullable<String> = nil,
      gmtOffset: GraphQLNullable<String> = nil,
      guests: GraphQLNullable<[CommerceUpdateOrderLineItemGuestInput]> = nil,
      isAcceptedTermsAndConditions: GraphQLNullable<Bool> = nil,
      isForcedSell: GraphQLNullable<Bool> = nil,
      isPurchasePoints: GraphQLNullable<Bool> = nil,
      isRemoveAllAddOns: GraphQLNullable<Bool> = nil,
      notifications: GraphQLNullable<CommerceOrderNotificationInput> = nil,
      orderRevisionNumber: Int32,
      paymentMethods: GraphQLNullable<[CommerceOrderPaymentMethodInput]> = nil,
      requestedBy: GraphQLNullable<String> = nil,
      reservationRevisionNumber: Int32,
      reserver: GraphQLNullable<String> = nil,
      syncToThirdParty: GraphQLNullable<[String]> = nil,
      orderId: GraphQLNullable<ID> = nil
    ) {
      __data = InputDict([
        "cartId": cartId,
        "paymentTrackingId": paymentTrackingId,
        "deviceTrackingToken": deviceTrackingToken,
        "propertyId": propertyId,
        "addOns": addOns,
        "agent": agent,
        "clarescoTravelAgent": clarescoTravelAgent,
        "comments": comments,
        "confirmationNumber": confirmationNumber,
        "externalConfirmationNumber": externalConfirmationNumber,
        "gmtOffset": gmtOffset,
        "guests": guests,
        "isAcceptedTermsAndConditions": isAcceptedTermsAndConditions,
        "isForcedSell": isForcedSell,
        "isPurchasePoints": isPurchasePoints,
        "isRemoveAllAddOns": isRemoveAllAddOns,
        "notifications": notifications,
        "orderRevisionNumber": orderRevisionNumber,
        "paymentMethods": paymentMethods,
        "requestedBy": requestedBy,
        "reservationRevisionNumber": reservationRevisionNumber,
        "reserver": reserver,
        "syncToThirdParty": syncToThirdParty,
        "orderId": orderId
      ])
    }

    @available(*, deprecated, message: "Arguments 'orderLineItemId, arrivalInfo, cartLineItemId, certificateIds, confirm, departureInfo, isDeductPoints' are deprecated.")
    public init(
      cartId: GraphQLNullable<ID> = nil,
      orderLineItemId: GraphQLNullable<ID> = nil,
      paymentTrackingId: GraphQLNullable<String> = nil,
      deviceTrackingToken: GraphQLNullable<String> = nil,
      propertyId: String,
      addOns: GraphQLNullable<[CommerceUpdateOrderLineItemAddOnsInput]> = nil,
      agent: GraphQLNullable<CommerceOrderAgentInput> = nil,
      arrivalInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> = nil,
      cartLineItemId: GraphQLNullable<ID> = nil,
      certificateIds: GraphQLNullable<[String]> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceUpdateOrderLineItemClarescoTravelAgentInput> = nil,
      comments: GraphQLNullable<[CommerceOrderCommentInput]> = nil,
      confirm: GraphQLNullable<Bool> = nil,
      confirmationNumber: String,
      departureInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> = nil,
      externalConfirmationNumber: GraphQLNullable<String> = nil,
      gmtOffset: GraphQLNullable<String> = nil,
      guests: GraphQLNullable<[CommerceUpdateOrderLineItemGuestInput]> = nil,
      isAcceptedTermsAndConditions: GraphQLNullable<Bool> = nil,
      isDeductPoints: GraphQLNullable<Bool> = nil,
      isForcedSell: GraphQLNullable<Bool> = nil,
      isPurchasePoints: GraphQLNullable<Bool> = nil,
      isRemoveAllAddOns: GraphQLNullable<Bool> = nil,
      notifications: GraphQLNullable<CommerceOrderNotificationInput> = nil,
      orderRevisionNumber: Int32,
      paymentMethods: GraphQLNullable<[CommerceOrderPaymentMethodInput]> = nil,
      requestedBy: GraphQLNullable<String> = nil,
      reservationRevisionNumber: Int32,
      reserver: GraphQLNullable<String> = nil,
      syncToThirdParty: GraphQLNullable<[String]> = nil,
      orderId: GraphQLNullable<ID> = nil
    ) {
      __data = InputDict([
        "cartId": cartId,
        "orderLineItemId": orderLineItemId,
        "paymentTrackingId": paymentTrackingId,
        "deviceTrackingToken": deviceTrackingToken,
        "propertyId": propertyId,
        "addOns": addOns,
        "agent": agent,
        "arrivalInfo": arrivalInfo,
        "cartLineItemId": cartLineItemId,
        "certificateIds": certificateIds,
        "clarescoTravelAgent": clarescoTravelAgent,
        "comments": comments,
        "confirm": confirm,
        "confirmationNumber": confirmationNumber,
        "departureInfo": departureInfo,
        "externalConfirmationNumber": externalConfirmationNumber,
        "gmtOffset": gmtOffset,
        "guests": guests,
        "isAcceptedTermsAndConditions": isAcceptedTermsAndConditions,
        "isDeductPoints": isDeductPoints,
        "isForcedSell": isForcedSell,
        "isPurchasePoints": isPurchasePoints,
        "isRemoveAllAddOns": isRemoveAllAddOns,
        "notifications": notifications,
        "orderRevisionNumber": orderRevisionNumber,
        "paymentMethods": paymentMethods,
        "requestedBy": requestedBy,
        "reservationRevisionNumber": reservationRevisionNumber,
        "reserver": reserver,
        "syncToThirdParty": syncToThirdParty,
        "orderId": orderId
      ])
    }

    /// Unique id of cart that contains the updated offer details to commit
    public var cartId: GraphQLNullable<ID> {
      get { __data["cartId"] }
      set { __data["cartId"] = newValue }
    }

    /// Unique identifier for the order line item to be updated. NOTE: Required for supporting cutover. Use the confirmation number for DTT and trip line item ID for EAPI.
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var orderLineItemId: GraphQLNullable<ID> {
      get { __data["orderLineItemId"] }
      set { __data["orderLineItemId"] = newValue }
    }

    /// Maglev transaction ID or Risk score tracking ID, required for credit card transactions (passed as X-Payment-Tracking-ID header to backend)
    public var paymentTrackingId: GraphQLNullable<String> {
      get { __data["paymentTrackingId"] }
      set { __data["paymentTrackingId"] = newValue }
    }

    /// InAuth Device Session ID (for fraud risk check)
    public var deviceTrackingToken: GraphQLNullable<String> {
      get { __data["deviceTrackingToken"] }
      set { __data["deviceTrackingToken"] = newValue }
    }

    /// Hotel code for which update is required, mandatory for dtt, not used by generic e-api flows
    public var propertyId: String {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// Requested room add-ons when creating a cart or adding item
    public var addOns: GraphQLNullable<[CommerceUpdateOrderLineItemAddOnsInput]> {
      get { __data["addOns"] }
      set { __data["addOns"] = newValue }
    }

    /// Travel agent
    public var agent: GraphQLNullable<CommerceOrderAgentInput> {
      get { __data["agent"] }
      set { __data["agent"] = newValue }
    }

    /// Information about when the guest is estimated to check-in to the property
    @available(*, deprecated, message: "Update the guest record instead")
    public var arrivalInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> {
      get { __data["arrivalInfo"] }
      set { __data["arrivalInfo"] = newValue }
    }

    /// The cart line item id to which the to apply certificates/awards. Needed for eapi only.
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var cartLineItemId: GraphQLNullable<ID> {
      get { __data["cartLineItemId"] }
      set { __data["cartLineItemId"] = newValue }
    }

    /// Free night awards to be applied to the order line item
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var certificateIds: GraphQLNullable<[String]> {
      get { __data["certificateIds"] }
      set { __data["certificateIds"] = newValue }
    }

    /// Claresco Travel Agent input for order creation
    public var clarescoTravelAgent: GraphQLNullable<CommerceUpdateOrderLineItemClarescoTravelAgentInput> {
      get { __data["clarescoTravelAgent"] }
      set { __data["clarescoTravelAgent"] = newValue }
    }

    /// User or Agent inputted comments
    public var comments: GraphQLNullable<[CommerceOrderCommentInput]> {
      get { __data["comments"] }
      set { __data["comments"] = newValue }
    }

    /// Used to confirm an update (two-step modification) - NOTE: only used for EAPI
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var confirm: GraphQLNullable<Bool> {
      get { __data["confirm"] }
      set { __data["confirm"] = newValue }
    }

    /// Confirmation number of the room for which update is required
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Information about when the guest plans to check-out of the property
    @available(*, deprecated, message: "Update the guest record instead")
    public var departureInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> {
      get { __data["departureInfo"] }
      set { __data["departureInfo"] = newValue }
    }

    /// Confirmation number from external booking
    public var externalConfirmationNumber: GraphQLNullable<String> {
      get { __data["externalConfirmationNumber"] }
      set { __data["externalConfirmationNumber"] = newValue }
    }

    /// Datetime offset (GMT)
    public var gmtOffset: GraphQLNullable<String> {
      get { __data["gmtOffset"] }
      set { __data["gmtOffset"] = newValue }
    }

    /// It updates the record of guests with their basic information such as name, contact numbers, email and addresses
    public var guests: GraphQLNullable<[CommerceUpdateOrderLineItemGuestInput]> {
      get { __data["guests"] }
      set { __data["guests"] = newValue }
    }

    /// Whether the customer accepted the terms and conditions
    public var isAcceptedTermsAndConditions: GraphQLNullable<Bool> {
      get { __data["isAcceptedTermsAndConditions"] }
      set { __data["isAcceptedTermsAndConditions"] = newValue }
    }

    /// Used to deduct points for a multi-room booking - NOTE: only used for EAPI
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var isDeductPoints: GraphQLNullable<Bool> {
      get { __data["isDeductPoints"] }
      set { __data["isDeductPoints"] = newValue }
    }

    /// Indicator to used if room to be sold forcefully at a given price
    public var isForcedSell: GraphQLNullable<Bool> {
      get { __data["isForcedSell"] }
      set { __data["isForcedSell"] = newValue }
    }

    /// Whether to purchase points when updating the reservation
    public var isPurchasePoints: GraphQLNullable<Bool> {
      get { __data["isPurchasePoints"] }
      set { __data["isPurchasePoints"] = newValue }
    }

    /// Indicates all SRCs should be removed, "addOns" field will be ignored
    public var isRemoveAllAddOns: GraphQLNullable<Bool> {
      get { __data["isRemoveAllAddOns"] }
      set { __data["isRemoveAllAddOns"] = newValue }
    }

    /// Trip item notification preference
    public var notifications: GraphQLNullable<CommerceOrderNotificationInput> {
      get { __data["notifications"] }
      set { __data["notifications"] = newValue }
    }

    /// Revision number of the order on which modification is being done, this field can be populated from orderRevisionNumber from retrieve order response
    public var orderRevisionNumber: Int32 {
      get { __data["orderRevisionNumber"] }
      set { __data["orderRevisionNumber"] = newValue }
    }

    /// List of payment methods selected by the user
    public var paymentMethods: GraphQLNullable<[CommerceOrderPaymentMethodInput]> {
      get { __data["paymentMethods"] }
      set { __data["paymentMethods"] = newValue }
    }

    /// A security token mandatory with basic authorization token used for a valid non-signed-in user.
    /// This is usually retrieved as part of the four factor lookup or the expanded order lookup.
    /// Will be sent to backend as x-requested-by header
    public var requestedBy: GraphQLNullable<String> {
      get { __data["requestedBy"] }
      set { __data["requestedBy"] = newValue }
    }

    /// Revision number of the confirmation or the line item on which modification is being done, this field can be populated from reservationRevisionNumber in retrieve order response
    public var reservationRevisionNumber: Int32 {
      get { __data["reservationRevisionNumber"] }
      set { __data["reservationRevisionNumber"] = newValue }
    }

    /// For Voice channels, Name of Original Caller or person's name who is doing the booking on traveler's behalf
    public var reserver: GraphQLNullable<String> {
      get { __data["reserver"] }
      set { __data["reserver"] = newValue }
    }

    /// Array of codes where Reservation should be synchronized with
    public var syncToThirdParty: GraphQLNullable<[String]> {
      get { __data["syncToThirdParty"] }
      set { __data["syncToThirdParty"] = newValue }
    }

    /// Order/Trip Id needed for non-dtt/claresco flow
    public var orderId: GraphQLNullable<ID> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }
  }

}