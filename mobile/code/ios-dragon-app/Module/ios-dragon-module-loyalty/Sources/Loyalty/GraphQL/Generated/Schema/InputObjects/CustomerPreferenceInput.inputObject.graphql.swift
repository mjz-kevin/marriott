// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for customer preference update
  struct CustomerPreferenceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      scope: GraphQLNullable<CustomerPreferenceScopeInput> = nil
    ) {
      __data = InputDict([
        "id": id,
        "scope": scope
      ])
    }

    /// id of the preference ex:'K1'
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Scope of the preference - ex: property level, brand level
    public var scope: GraphQLNullable<CustomerPreferenceScopeInput> {
      get { __data["scope"] }
      set { __data["scope"] = newValue }
    }
  }

}