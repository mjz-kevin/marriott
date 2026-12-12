// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Creates a New Trip with the given payload. When items in a shopping cart are Posted to a Trip, the shopping cart is emptied.
  struct CommerceCreateOrderInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartId: ID,
      paymentTrackingId: String,
      agent: GraphQLNullable<CommerceOrderAgentInput> = nil,
      cartLineItemGroups: [CommerceCreateOrderLineItemGroupInput],
      comments: GraphQLNullable<[CommerceOrderCommentInput]> = nil,
      deviceTrackingToken: GraphQLNullable<String> = nil,
      externalConfirmationNumber: GraphQLNullable<String> = nil,
      gmtOffset: GraphQLNullable<String> = nil,
      isPrintArrival: GraphQLNullable<Bool> = nil,
      loyaltyPrograms: GraphQLNullable<[CommerceCreateOrderLoyaltyProgramInput]> = nil,
      name: GraphQLNullable<String> = nil,
      notifications: GraphQLNullable<CommerceOrderNotificationInput> = nil,
      reserver: GraphQLNullable<String> = nil,
      rewardsLevel: GraphQLNullable<GraphQLEnum<CommerceRewardsLevel>> = nil,
      syncToThirdParty: GraphQLNullable<[String]> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceCreateOrderClarescoTravelAgentInput> = nil
    ) {
      __data = InputDict([
        "cartId": cartId,
        "paymentTrackingId": paymentTrackingId,
        "agent": agent,
        "cartLineItemGroups": cartLineItemGroups,
        "comments": comments,
        "deviceTrackingToken": deviceTrackingToken,
        "externalConfirmationNumber": externalConfirmationNumber,
        "gmtOffset": gmtOffset,
        "isPrintArrival": isPrintArrival,
        "loyaltyPrograms": loyaltyPrograms,
        "name": name,
        "notifications": notifications,
        "reserver": reserver,
        "rewardsLevel": rewardsLevel,
        "syncToThirdParty": syncToThirdParty,
        "clarescoTravelAgent": clarescoTravelAgent
      ])
    }

    /// Generated cart Id used to make the order
    public var cartId: ID {
      get { __data["cartId"] }
      set { __data["cartId"] = newValue }
    }

    /// Payment tracking ID (for fraud risk check)
    public var paymentTrackingId: String {
      get { __data["paymentTrackingId"] }
      set { __data["paymentTrackingId"] = newValue }
    }

    /// Travel agent
    public var agent: GraphQLNullable<CommerceOrderAgentInput> {
      get { __data["agent"] }
      set { __data["agent"] = newValue }
    }

    /// Additional inputs for cart line item groups
    public var cartLineItemGroups: [CommerceCreateOrderLineItemGroupInput] {
      get { __data["cartLineItemGroups"] }
      set { __data["cartLineItemGroups"] = newValue }
    }

    /// User or Agent inputted comments
    public var comments: GraphQLNullable<[CommerceOrderCommentInput]> {
      get { __data["comments"] }
      set { __data["comments"] = newValue }
    }

    /// InAuth Device Session ID (for fraud risk check)
    public var deviceTrackingToken: GraphQLNullable<String> {
      get { __data["deviceTrackingToken"] }
      set { __data["deviceTrackingToken"] = newValue }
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

    /// Whether to send reservation to PMS. (Replaces noPA, for situations where noPA should be set to true set this value to false. Supported for MARSHA properties only)
    public var isPrintArrival: GraphQLNullable<Bool> {
      get { __data["isPrintArrival"] }
      set { __data["isPrintArrival"] = newValue }
    }

    /// External partner loyalty programs
    public var loyaltyPrograms: GraphQLNullable<[CommerceCreateOrderLoyaltyProgramInput]> {
      get { __data["loyaltyPrograms"] }
      set { __data["loyaltyPrograms"] = newValue }
    }

    /// Name for this order
    public var name: GraphQLNullable<String> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// Trip item notification requests
    public var notifications: GraphQLNullable<CommerceOrderNotificationInput> {
      get { __data["notifications"] }
      set { __data["notifications"] = newValue }
    }

    /// For Voice channels, Name of Original Caller
    public var reserver: GraphQLNullable<String> {
      get { __data["reserver"] }
      set { __data["reserver"] = newValue }
    }

    /// What level of membership does the customer have
    public var rewardsLevel: GraphQLNullable<GraphQLEnum<CommerceRewardsLevel>> {
      get { __data["rewardsLevel"] }
      set { __data["rewardsLevel"] = newValue }
    }

    /// Array of codes where Reservation should be synchronized with
    public var syncToThirdParty: GraphQLNullable<[String]> {
      get { __data["syncToThirdParty"] }
      set { __data["syncToThirdParty"] = newValue }
    }

    /// Claresco Travel Agent input for order creation
    public var clarescoTravelAgent: GraphQLNullable<CommerceCreateOrderClarescoTravelAgentInput> {
      get { __data["clarescoTravelAgent"] }
      set { __data["clarescoTravelAgent"] = newValue }
    }
  }

}