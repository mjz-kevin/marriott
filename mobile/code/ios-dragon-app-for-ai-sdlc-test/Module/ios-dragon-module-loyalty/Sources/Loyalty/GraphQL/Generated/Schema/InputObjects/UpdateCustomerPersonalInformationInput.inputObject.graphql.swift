// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct UpdateCustomerPersonalInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      revisionToken: String,
      personalInformation: GraphQLNullable<CustomerPersonalInformationInput> = nil
    ) {
      __data = InputDict([
        "id": id,
        "revisionToken": revisionToken,
        "personalInformation": personalInformation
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

    /// Personal information attributes
    public var personalInformation: GraphQLNullable<CustomerPersonalInformationInput> {
      get { __data["personalInformation"] }
      set { __data["personalInformation"] = newValue }
    }
  }

}