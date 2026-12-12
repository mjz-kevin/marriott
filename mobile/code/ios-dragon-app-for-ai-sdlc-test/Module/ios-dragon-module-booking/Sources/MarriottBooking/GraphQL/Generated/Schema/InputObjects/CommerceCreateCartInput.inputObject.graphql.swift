// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Input to create a cart
  struct CommerceCreateCartInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: GraphQLNullable<ID> = nil,
      clarescoTravelAgent: GraphQLNullable<CommerceCreateCartClarescoTravelAgentInput> = nil,
      itemGroups: GraphQLNullable<[CommerceCreateCartItemGroupInput?]> = nil,
      usePersistentCartInd: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "clarescoTravelAgent": clarescoTravelAgent,
        "itemGroups": itemGroups,
        "usePersistentCartInd": usePersistentCartInd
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

    /// Details about the various products, quantity, guests, etc in the cart
    public var itemGroups: GraphQLNullable<[CommerceCreateCartItemGroupInput?]> {
      get { __data["itemGroups"] }
      set { __data["itemGroups"] = newValue }
    }

    /// Should a persistent cart be created as well (only needed for EAPI)
    public var usePersistentCartInd: GraphQLNullable<Bool> {
      get { __data["usePersistentCartInd"] }
      set { __data["usePersistentCartInd"] = newValue }
    }
  }

}