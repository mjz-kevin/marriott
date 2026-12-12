// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to update loyalty rewards
  struct UpdateLoyaltyRewardsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      rewards: RewardsInput,
      revisionToken: String
    ) {
      __data = InputDict([
        "customerId": customerId,
        "rewards": rewards,
        "revisionToken": revisionToken
      ])
    }

    /// customer id for which the rewards to be updated
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// currency, partners and programs fields
    public var rewards: RewardsInput {
      get { __data["rewards"] }
      set { __data["rewards"] = newValue }
    }

    /// Authorization key to be passed to make any changes
    public var revisionToken: String {
      get { __data["revisionToken"] }
      set { __data["revisionToken"] = newValue }
    }
  }

}