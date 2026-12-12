// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct ResetCustomerPasswordInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      username: String,
      frontDoorCode: GraphQLNullable<GraphQLEnum<CustomerAccountFrontDoor>> = nil,
      givenName: String,
      surname: String,
      country: String,
      postalCode: GraphQLNullable<String> = nil,
      otpPreference: GraphQLNullable<GraphQLEnum<OtpPreference>> = nil
    ) {
      __data = InputDict([
        "username": username,
        "frontDoorCode": frontDoorCode,
        "givenName": givenName,
        "surname": surname,
        "country": country,
        "postalCode": postalCode,
        "otpPreference": otpPreference
      ])
    }

    /// Email address or Rewards number
    public var username: String {
      get { __data["username"] }
      set { __data["username"] = newValue }
    }

    /// Declared front door code for the token request
    public var frontDoorCode: GraphQLNullable<GraphQLEnum<CustomerAccountFrontDoor>> {
      get { __data["frontDoorCode"] }
      set { __data["frontDoorCode"] = newValue }
    }

    /// Given name or first name
    public var givenName: String {
      get { __data["givenName"] }
      set { __data["givenName"] = newValue }
    }

    /// Surname or last name
    public var surname: String {
      get { __data["surname"] }
      set { __data["surname"] = newValue }
    }

    /// Country
    public var country: String {
      get { __data["country"] }
      set { __data["country"] = newValue }
    }

    /// Postal code
    public var postalCode: GraphQLNullable<String> {
      get { __data["postalCode"] }
      set { __data["postalCode"] = newValue }
    }

    /// Otp Preference
    public var otpPreference: GraphQLNullable<GraphQLEnum<OtpPreference>> {
      get { __data["otpPreference"] }
      set { __data["otpPreference"] = newValue }
    }
  }

}