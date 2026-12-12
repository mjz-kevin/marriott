// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Generate OTP for customer contact information input
  nonisolated struct GenerateAccountOneTimePasswordInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      phoneNumber: String,
      emailAddress: GraphQLNullable<String> = nil,
      checkAccountAssociation: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "phoneNumber": phoneNumber,
        "emailAddress": emailAddress,
        "checkAccountAssociation": checkAccountAssociation
      ])
    }

    /// verifies if the phone number is associated with a specific consumer profile
    public var phoneNumber: String {
      get { __data["phoneNumber"] }
      set { __data["phoneNumber"] = newValue }
    }

    /// verifies if the email address is associated with a specific consumer profile
    public var emailAddress: GraphQLNullable<String> {
      get { __data["emailAddress"] }
      set { __data["emailAddress"] = newValue }
    }

    /// Flag to tell whether Account association check needs to be done or not before OTP generation
    public var checkAccountAssociation: GraphQLNullable<Bool> {
      get { __data["checkAccountAssociation"] }
      set { __data["checkAccountAssociation"] = newValue }
    }
  }

}