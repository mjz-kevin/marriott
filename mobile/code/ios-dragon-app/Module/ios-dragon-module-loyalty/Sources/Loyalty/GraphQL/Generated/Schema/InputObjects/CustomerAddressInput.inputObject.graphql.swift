// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input to Update the Customer Address
  struct CustomerAddressInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<AddressType>> = nil,
      primary: GraphQLNullable<Bool> = nil,
      isMailable: GraphQLNullable<Bool> = nil,
      address: GraphQLNullable<CustomerAddressDetailsInput> = nil,
      localizedAddress: GraphQLNullable<CustomerAddressDetailsInput> = nil,
      localizedAddressLanguage: GraphQLNullable<LookupInput> = nil
    ) {
      __data = InputDict([
        "type": type,
        "primary": primary,
        "isMailable": isMailable,
        "address": address,
        "localizedAddress": localizedAddress,
        "localizedAddressLanguage": localizedAddressLanguage
      ])
    }

    public var type: GraphQLNullable<GraphQLEnum<AddressType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Is this the primary address
    public var primary: GraphQLNullable<Bool> {
      get { __data["primary"] }
      set { __data["primary"] = newValue }
    }

    /// Is this a mailable address
    public var isMailable: GraphQLNullable<Bool> {
      get { __data["isMailable"] }
      set { __data["isMailable"] = newValue }
    }

    /// Address details
    public var address: GraphQLNullable<CustomerAddressDetailsInput> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    /// Localized Address
    public var localizedAddress: GraphQLNullable<CustomerAddressDetailsInput> {
      get { __data["localizedAddress"] }
      set { __data["localizedAddress"] = newValue }
    }

    /// Localization language
    public var localizedAddressLanguage: GraphQLNullable<LookupInput> {
      get { __data["localizedAddressLanguage"] }
      set { __data["localizedAddressLanguage"] = newValue }
    }
  }

}