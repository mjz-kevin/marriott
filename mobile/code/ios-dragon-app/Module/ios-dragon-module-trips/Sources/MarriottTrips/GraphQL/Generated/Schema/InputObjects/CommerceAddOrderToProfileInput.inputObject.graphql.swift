// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Inputs for associating an order to a member profile
  struct CommerceAddOrderToProfileInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: GraphQLNullable<ID> = nil,
      orderId: ID,
      confirmationNumber: ID,
      propertyId: String,
      orderRevisionNumber: Int32,
      reservationRevisionNumber: Int32,
      requestedBy: GraphQLNullable<String> = nil,
      rewardsNumber: GraphQLNullable<String> = nil,
      isApplyRewardsNumberToAllSiblings: GraphQLNullable<Bool> = nil,
      givenName: String,
      surname: String
    ) {
      __data = InputDict([
        "customerId": customerId,
        "orderId": orderId,
        "confirmationNumber": confirmationNumber,
        "propertyId": propertyId,
        "orderRevisionNumber": orderRevisionNumber,
        "reservationRevisionNumber": reservationRevisionNumber,
        "requestedBy": requestedBy,
        "rewardsNumber": rewardsNumber,
        "isApplyRewardsNumberToAllSiblings": isApplyRewardsNumberToAllSiblings,
        "givenName": givenName,
        "surname": surname
      ])
    }

    @available(*, deprecated, message: "Argument 'lineItemId' is deprecated.")
    public init(
      customerId: GraphQLNullable<ID> = nil,
      lineItemId: GraphQLNullable<ID> = nil,
      orderId: ID,
      confirmationNumber: ID,
      propertyId: String,
      orderRevisionNumber: Int32,
      reservationRevisionNumber: Int32,
      requestedBy: GraphQLNullable<String> = nil,
      rewardsNumber: GraphQLNullable<String> = nil,
      isApplyRewardsNumberToAllSiblings: GraphQLNullable<Bool> = nil,
      givenName: String,
      surname: String
    ) {
      __data = InputDict([
        "customerId": customerId,
        "lineItemId": lineItemId,
        "orderId": orderId,
        "confirmationNumber": confirmationNumber,
        "propertyId": propertyId,
        "orderRevisionNumber": orderRevisionNumber,
        "reservationRevisionNumber": reservationRevisionNumber,
        "requestedBy": requestedBy,
        "rewardsNumber": rewardsNumber,
        "isApplyRewardsNumberToAllSiblings": isApplyRewardsNumberToAllSiblings,
        "givenName": givenName,
        "surname": surname
      ])
    }

    /// Alternate customer ID. Either customerId or rewards number must be provided.
    public var customerId: GraphQLNullable<ID> {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Line Item ID
    @available(*, deprecated, message: "Needed to support EAPI only, should be removed once EAPI is retired")
    public var lineItemId: GraphQLNullable<ID> {
      get { __data["lineItemId"] }
      set { __data["lineItemId"] = newValue }
    }

    /// Order ID
    public var orderId: ID {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Confirmation Number or Line item ID
    public var confirmationNumber: ID {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Hotel code for which update is required, mandatory for dtt, not used by generic e-api flows
    public var propertyId: String {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// Revision number of the order on which modification is being done, this field can be populated from orderRevisionNumber from retrieve order response
    public var orderRevisionNumber: Int32 {
      get { __data["orderRevisionNumber"] }
      set { __data["orderRevisionNumber"] = newValue }
    }

    /// Revision number of the confirmation or the line item on which modification is being done, this field can be populated from reservationRevisionNumber in retrieve order response
    public var reservationRevisionNumber: Int32 {
      get { __data["reservationRevisionNumber"] }
      set { __data["reservationRevisionNumber"] = newValue }
    }

    /// Source info who is making this request (will be passed as X-Requested-By in headers)
    public var requestedBy: GraphQLNullable<String> {
      get { __data["requestedBy"] }
      set { __data["requestedBy"] = newValue }
    }

    /// Rewards number or profile to be associated with. Either customerId or rewards number must be provided.
    public var rewardsNumber: GraphQLNullable<String> {
      get { __data["rewardsNumber"] }
      set { __data["rewardsNumber"] = newValue }
    }

    /// Specifies if the Bonvoy number should be applied across all line-items within a multi-room booking. When set to true, the Bonvoy number extended to all line-items under the same Order. If set to false or omitted, benefits apply only to the specific line-item associated with the Bonvoy number update and that line-item will be de-linked and created as a new Order, while other line-items remain unaffected. This attribute defaults to false if not specified.
    public var isApplyRewardsNumberToAllSiblings: GraphQLNullable<Bool> {
      get { __data["isApplyRewardsNumberToAllSiblings"] }
      set { __data["isApplyRewardsNumberToAllSiblings"] = newValue }
    }

    /// First name of primary guest
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Last name of primary guest
    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }
  }

}