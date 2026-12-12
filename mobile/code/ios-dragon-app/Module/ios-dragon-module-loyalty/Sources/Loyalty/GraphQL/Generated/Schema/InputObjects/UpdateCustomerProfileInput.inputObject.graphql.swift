// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct UpdateCustomerProfileInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      revisionToken: String,
      profile: GraphQLNullable<CustomerProfileInput> = nil
    ) {
      __data = InputDict([
        "id": id,
        "revisionToken": revisionToken,
        "profile": profile
      ])
    }

    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Customer revisionToken for update flows
    public var revisionToken: String {
      get { __data["revisionToken"] }
      set { __data["revisionToken"] = newValue }
    }

    public var profile: GraphQLNullable<CustomerProfileInput> {
      get { __data["profile"] }
      set { __data["profile"] = newValue }
    }
  }

}