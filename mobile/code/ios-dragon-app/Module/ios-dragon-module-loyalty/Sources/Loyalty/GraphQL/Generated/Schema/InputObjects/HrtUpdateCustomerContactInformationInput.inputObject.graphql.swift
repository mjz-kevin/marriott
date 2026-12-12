// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for Hrt update customer contact information
  struct HrtUpdateCustomerContactInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      revisionToken: String,
      contactInformation: GraphQLNullable<CustomerContactInformationInput> = nil
    ) {
      __data = InputDict([
        "id": id,
        "revisionToken": revisionToken,
        "contactInformation": contactInformation
      ])
    }

    /// Customer identifier, also known as alternate customer ID (altCustId)
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Customer revisionToken for update flows
    public var revisionToken: String {
      get { __data["revisionToken"] }
      set { __data["revisionToken"] = newValue }
    }

    /// Contact information
    public var contactInformation: GraphQLNullable<CustomerContactInformationInput> {
      get { __data["contactInformation"] }
      set { __data["contactInformation"] = newValue }
    }
  }

}