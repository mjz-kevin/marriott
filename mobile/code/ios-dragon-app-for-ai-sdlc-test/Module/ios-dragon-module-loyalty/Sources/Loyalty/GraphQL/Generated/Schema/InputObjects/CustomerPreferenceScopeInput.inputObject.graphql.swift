// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for Custoner Preference Scope
  struct CustomerPreferenceScopeInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<LookupInput> = nil,
      value: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "type": type,
        "value": value
      ])
    }

    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    public var value: GraphQLNullable<String> {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}