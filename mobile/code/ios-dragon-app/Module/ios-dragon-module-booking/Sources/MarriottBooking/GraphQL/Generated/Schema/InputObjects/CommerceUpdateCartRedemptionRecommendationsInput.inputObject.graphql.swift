// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The various ways in which award recommendations can be sent to modify a cart
  struct CommerceUpdateCartRedemptionRecommendationsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartLineItemGroupId: ID,
      awardRecommendations: GraphQLNullable<[CommerceUpdateCartAwardRecommendationsInput?]> = nil,
      isApplyFnaWithTopOff: Bool,
      isFreeNightAwardRequired: Bool,
      isFullPointsRequired: Bool,
      redemptionOptionsSelection: GraphQLNullable<[GraphQLEnum<CommerceCartRedemptionOptionsSelection>?]> = nil,
      confirmationNumber: GraphQLNullable<String> = nil,
      redemptionTransactionId: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "cartLineItemGroupId": cartLineItemGroupId,
        "awardRecommendations": awardRecommendations,
        "isApplyFnaWithTopOff": isApplyFnaWithTopOff,
        "isFreeNightAwardRequired": isFreeNightAwardRequired,
        "isFullPointsRequired": isFullPointsRequired,
        "redemptionOptionsSelection": redemptionOptionsSelection,
        "confirmationNumber": confirmationNumber,
        "redemptionTransactionId": redemptionTransactionId
      ])
    }

    /// The line item group id, unique id of the group of line items which are present inside the cart
    public var cartLineItemGroupId: ID {
      get { __data["cartLineItemGroupId"] }
      set { __data["cartLineItemGroupId"] = newValue }
    }

    /// The actual award recommendations information which needs to be used or applied to the cart
    public var awardRecommendations: GraphQLNullable<[CommerceUpdateCartAwardRecommendationsInput?]> {
      get { __data["awardRecommendations"] }
      set { __data["awardRecommendations"] = newValue }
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

    /// This is the redemption option which user selects
    public var redemptionOptionsSelection: GraphQLNullable<[GraphQLEnum<CommerceCartRedemptionOptionsSelection>?]> {
      get { __data["redemptionOptionsSelection"] }
      set { __data["redemptionOptionsSelection"] = newValue }
    }

    /// Confirmation number required when modifying an existing reservation
    public var confirmationNumber: GraphQLNullable<String> {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Marriott Redemption Reservation Transaction Id required when modifying an existing reservation
    public var redemptionTransactionId: GraphQLNullable<String> {
      get { __data["redemptionTransactionId"] }
      set { __data["redemptionTransactionId"] = newValue }
    }
  }

}