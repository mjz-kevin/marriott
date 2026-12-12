// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Lookup Customer by Profiles input fields
  nonisolated struct LookupCustomerProfilesInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      email: String,
      firstName: String,
      lastName: String,
      country: String,
      sendEmail: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "email": email,
        "firstName": firstName,
        "lastName": lastName,
        "country": country,
        "sendEmail": sendEmail
      ])
    }

    /// Email
    public var email: String {
      get { __data["email"] }
      set { __data["email"] = newValue }
    }

    /// First name
    public var firstName: String {
      get { __data["firstName"] }
      set { __data["firstName"] = newValue }
    }

    /// Surname or last name
    public var lastName: String {
      get { __data["lastName"] }
      set { __data["lastName"] = newValue }
    }

    /// Country Code
    public var country: String {
      get { __data["country"] }
      set { __data["country"] = newValue }
    }

    /// Send Email with rewards number
    public var sendEmail: GraphQLNullable<Bool> {
      get { __data["sendEmail"] }
      set { __data["sendEmail"] = newValue }
    }
  }

}