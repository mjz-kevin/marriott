// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to update reward partner
  struct RewardsPartnerInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      account: GraphQLNullable<String> = nil,
      preferred: GraphQLNullable<Bool> = nil,
      code: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "account": account,
        "preferred": preferred,
        "code": code
      ])
    }

    public var account: GraphQLNullable<String> {
      get { __data["account"] }
      set { __data["account"] = newValue }
    }

    public var preferred: GraphQLNullable<Bool> {
      get { __data["preferred"] }
      set { __data["preferred"] = newValue }
    }

    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}