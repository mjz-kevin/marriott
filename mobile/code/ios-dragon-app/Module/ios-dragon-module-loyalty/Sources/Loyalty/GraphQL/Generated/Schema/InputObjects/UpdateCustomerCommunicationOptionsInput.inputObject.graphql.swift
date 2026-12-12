// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct UpdateCustomerCommunicationOptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      revisionToken: String,
      options: GraphQLNullable<[CustomerCommunicationOptionInput?]> = nil,
      updateAuthText: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "revisionToken": revisionToken,
        "options": options,
        "updateAuthText": updateAuthText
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

    public var options: GraphQLNullable<[CustomerCommunicationOptionInput?]> {
      get { __data["options"] }
      set { __data["options"] = newValue }
    }

    public var updateAuthText: GraphQLNullable<String> {
      get { __data["updateAuthText"] }
      set { __data["updateAuthText"] = newValue }
    }
  }

}