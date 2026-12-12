// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct UpdateCustomerSubscriptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      subscriptions: GraphQLNullable<[CustomerSubscriptionInput?]> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "subscriptions": subscriptions
      ])
    }

    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    public var subscriptions: GraphQLNullable<[CustomerSubscriptionInput?]> {
      get { __data["subscriptions"] }
      set { __data["subscriptions"] = newValue }
    }
  }

}