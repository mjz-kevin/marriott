// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input to Update the Customer Address
  nonisolated struct EnrollCustomerAddressInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      primary: GraphQLNullable<Bool> = nil,
      address: GraphQLNullable<EnrollCustomerAddressDetailsInput> = nil,
      localizedAddress: GraphQLNullable<EnrollCustomerAddressDetailsInput> = nil,
      localizedAddressLanguage: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "primary": primary,
        "address": address,
        "localizedAddress": localizedAddress,
        "localizedAddressLanguage": localizedAddressLanguage
      ])
    }

    /// Is this primary address
    public var primary: GraphQLNullable<Bool> {
      get { __data["primary"] }
      set { __data["primary"] = newValue }
    }

    /// English Address
    public var address: GraphQLNullable<EnrollCustomerAddressDetailsInput> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    /// Localized Address
    public var localizedAddress: GraphQLNullable<EnrollCustomerAddressDetailsInput> {
      get { __data["localizedAddress"] }
      set { __data["localizedAddress"] = newValue }
    }

    /// Localization language
    public var localizedAddressLanguage: GraphQLNullable<String> {
      get { __data["localizedAddressLanguage"] }
      set { __data["localizedAddressLanguage"] = newValue }
    }
  }

}