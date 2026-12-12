// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Activate a customer account
  nonisolated struct ActivateCustomerInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      rewardsNumber: String,
      activationSource: GraphQLNullable<String> = nil,
      givenName: String,
      surname: String,
      emailAddress: GraphQLNullable<CustomerEmailAddressInput> = nil,
      phone: GraphQLNullable<CustomerPhoneInput> = nil,
      countryCode: String,
      postalCode: GraphQLNullable<String> = nil,
      addressType: GraphQLNullable<GraphQLEnum<AddressType>> = nil,
      password: String,
      communicationPreferences: GraphQLNullable<[EnrollmentCommunicationPreference?]> = nil,
      enrollmentSource: GraphQLNullable<String> = nil,
      currencyCode: GraphQLNullable<String> = nil,
      programs: GraphQLNullable<[EnrollmentRewardsProgramInput?]> = nil,
      sendEnrollmentEmail: GraphQLNullable<Bool> = nil,
      otpValidationInput: GraphQLNullable<OtpValidationInput> = nil
    ) {
      __data = InputDict([
        "rewardsNumber": rewardsNumber,
        "activationSource": activationSource,
        "givenName": givenName,
        "surname": surname,
        "emailAddress": emailAddress,
        "phone": phone,
        "countryCode": countryCode,
        "postalCode": postalCode,
        "addressType": addressType,
        "password": password,
        "communicationPreferences": communicationPreferences,
        "enrollmentSource": enrollmentSource,
        "currencyCode": currencyCode,
        "programs": programs,
        "sendEnrollmentEmail": sendEnrollmentEmail,
        "otpValidationInput": otpValidationInput
      ])
    }

    /// Rewards number/ID
    public var rewardsNumber: String {
      get { __data["rewardsNumber"] }
      set { __data["rewardsNumber"] = newValue }
    }

    /// Activation source
    public var activationSource: GraphQLNullable<String> {
      get { __data["activationSource"] }
      set { __data["activationSource"] = newValue }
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

    /// Email address
    public var emailAddress: GraphQLNullable<CustomerEmailAddressInput> {
      get { __data["emailAddress"] }
      set { __data["emailAddress"] = newValue }
    }

    /// Phone number
    public var phone: GraphQLNullable<CustomerPhoneInput> {
      get { __data["phone"] }
      set { __data["phone"] = newValue }
    }

    /// Country or Region
    public var countryCode: String {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Postal code
    public var postalCode: GraphQLNullable<String> {
      get { __data["postalCode"] }
      set { __data["postalCode"] = newValue }
    }

    /// Address type
    public var addressType: GraphQLNullable<GraphQLEnum<AddressType>> {
      get { __data["addressType"] }
      set { __data["addressType"] = newValue }
    }

    /// Password
    public var password: String {
      get { __data["password"] }
      set { __data["password"] = newValue }
    }

    /// Opt-in preferences
    public var communicationPreferences: GraphQLNullable<[EnrollmentCommunicationPreference?]> {
      get { __data["communicationPreferences"] }
      set { __data["communicationPreferences"] = newValue }
    }

    /// Enrollment source
    public var enrollmentSource: GraphQLNullable<String> {
      get { __data["enrollmentSource"] }
      set { __data["enrollmentSource"] = newValue }
    }

    /// Reward currency type
    public var currencyCode: GraphQLNullable<String> {
      get { __data["currencyCode"] }
      set { __data["currencyCode"] = newValue }
    }

    /// Reward programs
    public var programs: GraphQLNullable<[EnrollmentRewardsProgramInput?]> {
      get { __data["programs"] }
      set { __data["programs"] = newValue }
    }

    /// Send enrollment email
    public var sendEnrollmentEmail: GraphQLNullable<Bool> {
      get { __data["sendEnrollmentEmail"] }
      set { __data["sendEnrollmentEmail"] = newValue }
    }

    /// Before the customer activates their account, the validation needs to be performed for otp using otp sent to the phone and transactionId
    public var otpValidationInput: GraphQLNullable<OtpValidationInput> {
      get { __data["otpValidationInput"] }
      set { __data["otpValidationInput"] = newValue }
    }
  }

}