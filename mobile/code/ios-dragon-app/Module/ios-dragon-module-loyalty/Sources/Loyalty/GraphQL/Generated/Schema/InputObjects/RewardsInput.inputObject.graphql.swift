// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Values that needs to be modified in Loyalty Rewards
  struct RewardsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      currency: GraphQLNullable<String> = nil,
      partners: GraphQLNullable<[RewardsPartnerInput?]> = nil,
      programs: GraphQLNullable<[RewardsProgramInput?]> = nil
    ) {
      __data = InputDict([
        "currency": currency,
        "partners": partners,
        "programs": programs
      ])
    }

    /// currency type eg: 'MI'
    public var currency: GraphQLNullable<String> {
      get { __data["currency"] }
      set { __data["currency"] = newValue }
    }

    /// rewards-partner type
    public var partners: GraphQLNullable<[RewardsPartnerInput?]> {
      get { __data["partners"] }
      set { __data["partners"] = newValue }
    }

    /// reward program type
    public var programs: GraphQLNullable<[RewardsProgramInput?]> {
      get { __data["programs"] }
      set { __data["programs"] = newValue }
    }
  }

}