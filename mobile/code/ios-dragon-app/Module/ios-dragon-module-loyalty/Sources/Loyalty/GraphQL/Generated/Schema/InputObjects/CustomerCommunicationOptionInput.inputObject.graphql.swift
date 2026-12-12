// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerCommunicationOptionInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<LookupInput> = nil,
      method: GraphQLNullable<LookupInput> = nil,
      subscribed: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "type": type,
        "method": method,
        "subscribed": subscribed
      ])
    }

    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    public var method: GraphQLNullable<LookupInput> {
      get { __data["method"] }
      set { __data["method"] = newValue }
    }

    public var subscribed: GraphQLNullable<Bool> {
      get { __data["subscribed"] }
      set { __data["subscribed"] = newValue }
    }
  }

}