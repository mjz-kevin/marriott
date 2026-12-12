// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Details about the order line item to be modified
  struct CommerceCreateCartToModifyOrderInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: GraphQLNullable<ID> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceCreateCartClarescoTravelAgentInput> = nil,
      confirmationNumber: String,
      itemGroups: GraphQLNullable<[CommerceCreateCartToModifyOrderItemGroupInput]> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "clarescoTravelAgent": clarescoTravelAgent,
        "confirmationNumber": confirmationNumber,
        "itemGroups": itemGroups
      ])
    }

    /// Customer identifier, also known as alternate customer ID (altCustId)
    public var customerId: GraphQLNullable<ID> {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Claresco Travel Agent input
    public var clarescoTravelAgent: GraphQLNullable<CommerceCreateCartClarescoTravelAgentInput> {
      get { __data["clarescoTravelAgent"] }
      set { __data["clarescoTravelAgent"] = newValue }
    }

    /// Order line item confirmation/reservation number
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Details about the various products, quantity, guests, etc in the cart
    public var itemGroups: GraphQLNullable<[CommerceCreateCartToModifyOrderItemGroupInput]> {
      get { __data["itemGroups"] }
      set { __data["itemGroups"] = newValue }
    }
  }

}