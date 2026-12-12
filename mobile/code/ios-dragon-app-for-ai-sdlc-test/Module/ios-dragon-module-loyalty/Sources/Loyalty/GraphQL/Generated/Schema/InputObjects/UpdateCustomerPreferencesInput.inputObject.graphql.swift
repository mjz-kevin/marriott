// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct UpdateCustomerPreferencesInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      revisionToken: String,
      roomPreferencePriority: GraphQLNullable<LookupInput> = nil,
      preferences: GraphQLNullable<[CustomerPreferenceInput?]> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "revisionToken": revisionToken,
        "roomPreferencePriority": roomPreferencePriority,
        "preferences": preferences
      ])
    }

    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Customer revisionToken for update flows
    public var revisionToken: String {
      get { __data["revisionToken"] }
      set { __data["revisionToken"] = newValue }
    }

    public var roomPreferencePriority: GraphQLNullable<LookupInput> {
      get { __data["roomPreferencePriority"] }
      set { __data["roomPreferencePriority"] = newValue }
    }

    public var preferences: GraphQLNullable<[CustomerPreferenceInput?]> {
      get { __data["preferences"] }
      set { __data["preferences"] = newValue }
    }
  }

}