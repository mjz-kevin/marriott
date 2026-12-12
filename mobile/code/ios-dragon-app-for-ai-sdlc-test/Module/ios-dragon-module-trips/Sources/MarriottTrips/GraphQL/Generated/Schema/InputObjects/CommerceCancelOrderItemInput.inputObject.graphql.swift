// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Values required to be passed when canceling the individual line items using the trip confirmation number
  struct CommerceCancelOrderItemInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cancellationReason: GraphQLNullable<String> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceCancelOrderClarescoTravelAgentInput> = nil,
      confirmationNumber: String,
      isWaiveFees: GraphQLNullable<Bool> = nil,
      notifications: GraphQLNullable<CommerceOrderNotificationInput> = nil,
      requestedBy: GraphQLNullable<String> = nil,
      requester: CommerceCancelOrderCancellationRequestedByInput
    ) {
      __data = InputDict([
        "cancellationReason": cancellationReason,
        "clarescoTravelAgent": clarescoTravelAgent,
        "confirmationNumber": confirmationNumber,
        "isWaiveFees": isWaiveFees,
        "notifications": notifications,
        "requestedBy": requestedBy,
        "requester": requester
      ])
    }

    @available(*, deprecated, message: "Argument 'orderId' is deprecated.")
    public init(
      orderId: GraphQLNullable<ID> = nil,
      cancellationReason: GraphQLNullable<String> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceCancelOrderClarescoTravelAgentInput> = nil,
      confirmationNumber: String,
      isWaiveFees: GraphQLNullable<Bool> = nil,
      notifications: GraphQLNullable<CommerceOrderNotificationInput> = nil,
      requestedBy: GraphQLNullable<String> = nil,
      requester: CommerceCancelOrderCancellationRequestedByInput
    ) {
      __data = InputDict([
        "orderId": orderId,
        "cancellationReason": cancellationReason,
        "clarescoTravelAgent": clarescoTravelAgent,
        "confirmationNumber": confirmationNumber,
        "isWaiveFees": isWaiveFees,
        "notifications": notifications,
        "requestedBy": requestedBy,
        "requester": requester
      ])
    }

    /// Order/Trip Id needed for non-dtt/claresco flow
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var orderId: GraphQLNullable<ID> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Reservation cancellation reasons
    public var cancellationReason: GraphQLNullable<String> {
      get { __data["cancellationReason"] }
      set { __data["cancellationReason"] = newValue }
    }

    /// Claresco Travel Agent input
    public var clarescoTravelAgent: GraphQLNullable<CommerceCancelOrderClarescoTravelAgentInput> {
      get { __data["clarescoTravelAgent"] }
      set { __data["clarescoTravelAgent"] = newValue }
    }

    /// Marriott confirmation number for room reservation which needs to be canceled
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// The agents have the ability to apply override the cancellation fee so Channel will be sending and override flag and Order to pass this to res so that the fee can be waved.
    /// Note that Agent will not have the ability to change the amount. In case of MRB all or one of the rooms can have apply Override the cancellation fee
    public var isWaiveFees: GraphQLNullable<Bool> {
      get { __data["isWaiveFees"] }
      set { __data["isWaiveFees"] = newValue }
    }

    /// Trip cancellation notification preference
    public var notifications: GraphQLNullable<CommerceOrderNotificationInput> {
      get { __data["notifications"] }
      set { __data["notifications"] = newValue }
    }

    /// A security token mandatory with basic authorization token used for a valid non-signed-in user.
    /// This is usually retrieved as part of the four factor lookup or the expanded order lookup.
    /// Will be sent to backend as x-requested-by header
    public var requestedBy: GraphQLNullable<String> {
      get { __data["requestedBy"] }
      set { __data["requestedBy"] = newValue }
    }

    /// Person details who requested cancellation
    public var requester: CommerceCancelOrderCancellationRequestedByInput {
      get { __data["requester"] }
      set { __data["requester"] = newValue }
    }
  }

}