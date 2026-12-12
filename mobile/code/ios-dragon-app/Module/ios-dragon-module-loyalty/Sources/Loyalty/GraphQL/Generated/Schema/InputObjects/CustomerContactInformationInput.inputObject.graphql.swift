// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to Update Contact Information of the Customer
  struct CustomerContactInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      addresses: GraphQLNullable<[CustomerAddressInput?]> = nil,
      emails: GraphQLNullable<[CustomerEmailAddressInput?]> = nil,
      phones: GraphQLNullable<[CustomerPhoneInput?]> = nil
    ) {
      __data = InputDict([
        "addresses": addresses,
        "emails": emails,
        "phones": phones
      ])
    }

    /// Physical addresses
    public var addresses: GraphQLNullable<[CustomerAddressInput?]> {
      get { __data["addresses"] }
      set { __data["addresses"] = newValue }
    }

    /// Email addresses
    public var emails: GraphQLNullable<[CustomerEmailAddressInput?]> {
      get { __data["emails"] }
      set { __data["emails"] = newValue }
    }

    /// Phone numbers
    public var phones: GraphQLNullable<[CustomerPhoneInput?]> {
      get { __data["phones"] }
      set { __data["phones"] = newValue }
    }
  }

}