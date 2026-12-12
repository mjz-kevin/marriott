// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct ChallengeUserAdaptiveInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      locale: String,
      isResendOtp: Bool,
      sessionId: String,
      alternateCustomerId: String,
      emailAddress: GraphQLNullable<String> = nil,
      phoneNumber: GraphQLNullable<String> = nil,
      mfaOption: GraphQLEnum<MfaOptionType>,
      isElevateToken: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "locale": locale,
        "isResendOtp": isResendOtp,
        "sessionId": sessionId,
        "alternateCustomerId": alternateCustomerId,
        "emailAddress": emailAddress,
        "phoneNumber": phoneNumber,
        "mfaOption": mfaOption,
        "isElevateToken": isElevateToken
      ])
    }

    /// Locale to translate mail content
    public var locale: String {
      get { __data["locale"] }
      set { __data["locale"] = newValue }
    }

    /// TRUE Flag to be used incase of Resend Code(OTP)
    public var isResendOtp: Bool {
      get { __data["isResendOtp"] }
      set { __data["isResendOtp"] = newValue }
    }

    /// Session id Identifier from ForgeRock
    public var sessionId: String {
      get { __data["sessionId"] }
      set { __data["sessionId"] = newValue }
    }

    /// user identifiers using alternate customer id
    public var alternateCustomerId: String {
      get { __data["alternateCustomerId"] }
      set { __data["alternateCustomerId"] = newValue }
    }

    /// Customer mail Address
    public var emailAddress: GraphQLNullable<String> {
      get { __data["emailAddress"] }
      set { __data["emailAddress"] = newValue }
    }

    /// Customer PhoneNumber combination of countryCode + areaCode + phoneNumber
    public var phoneNumber: GraphQLNullable<String> {
      get { __data["phoneNumber"] }
      set { __data["phoneNumber"] = newValue }
    }

    /// Identifier(OOB_SMS or OTP_EMAIL)
    public var mfaOption: GraphQLEnum<MfaOptionType> {
      get { __data["mfaOption"] }
      set { __data["mfaOption"] = newValue }
    }

    /// to generate elevate token we need to pass the flag as true
    public var isElevateToken: GraphQLNullable<Bool> {
      get { __data["isElevateToken"] }
      set { __data["isElevateToken"] = newValue }
    }
  }

}