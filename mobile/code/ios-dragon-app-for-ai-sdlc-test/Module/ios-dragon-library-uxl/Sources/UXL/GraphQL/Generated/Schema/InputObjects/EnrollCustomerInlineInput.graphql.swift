// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct EnrollCustomerInlineInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      enrollmentType: GraphQLNullable<GraphQLEnum<EnrollmentType>> = nil,
      givenName: String,
      surname: String,
      localizedName: GraphQLNullable<CustomerNameInput> = nil,
      localizedLanguage: GraphQLNullable<LookupInput> = nil,
      emailAddress: GraphQLNullable<CustomerEmailAddressInput> = nil,
      phone: GraphQLNullable<CustomerPhoneInput> = nil,
      addresses: GraphQLNullable<[EnrollCustomerAddressInput?]> = nil,
      password: GraphQLNullable<String> = nil,
      communicationPreferences: GraphQLNullable<[EnrollmentCommunicationPreference?]> = nil,
      enrollmentSource: GraphQLNullable<String> = nil,
      currencyCode: GraphQLNullable<String> = nil,
      programs: GraphQLNullable<[EnrollmentRewardsProgramInput?]> = nil,
      sendEnrollmentEmail: GraphQLNullable<Bool> = nil,
      privacyConsents: GraphQLNullable<[EnrollmentPrivacyConsents?]> = nil,
      redirectUri: String,
      scope: String,
      state: String,
      deviceInformation: String,
      orderId: GraphQLNullable<String> = nil,
      startDate: GraphQLNullable<Date> = nil,
      promotionIds: GraphQLNullable<[ID]> = nil,
      otpValidationInput: GraphQLNullable<OtpValidationInput> = nil,
      preferredLanguage: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "enrollmentType": enrollmentType,
        "givenName": givenName,
        "surname": surname,
        "localizedName": localizedName,
        "localizedLanguage": localizedLanguage,
        "emailAddress": emailAddress,
        "phone": phone,
        "addresses": addresses,
        "password": password,
        "communicationPreferences": communicationPreferences,
        "enrollmentSource": enrollmentSource,
        "currencyCode": currencyCode,
        "programs": programs,
        "sendEnrollmentEmail": sendEnrollmentEmail,
        "privacyConsents": privacyConsents,
        "redirectUri": redirectUri,
        "scope": scope,
        "state": state,
        "deviceInformation": deviceInformation,
        "orderId": orderId,
        "startDate": startDate,
        "promotionIds": promotionIds,
        "otpValidationInput": otpValidationInput,
        "preferredLanguage": preferredLanguage
      ])
    }

    /// Customer enrollment type. required if enrollmentType is no password
    public var enrollmentType: GraphQLNullable<GraphQLEnum<EnrollmentType>> {
      get { __data["enrollmentType"] }
      set { __data["enrollmentType"] = newValue }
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

    /// Localized name
    public var localizedName: GraphQLNullable<CustomerNameInput> {
      get { __data["localizedName"] }
      set { __data["localizedName"] = newValue }
    }

    /// Local language
    public var localizedLanguage: GraphQLNullable<LookupInput> {
      get { __data["localizedLanguage"] }
      set { __data["localizedLanguage"] = newValue }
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

    /// Address details
    public var addresses: GraphQLNullable<[EnrollCustomerAddressInput?]> {
      get { __data["addresses"] }
      set { __data["addresses"] = newValue }
    }

    /// Password
    public var password: GraphQLNullable<String> {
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

    /// Privacy Consents
    public var privacyConsents: GraphQLNullable<[EnrollmentPrivacyConsents?]> {
      get { __data["privacyConsents"] }
      set { __data["privacyConsents"] = newValue }
    }

    /// Redirect URI for authorization to which the response will be sent, like https://www.marriott.com - it is used to sign up the account
    public var redirectUri: String {
      get { __data["redirectUri"] }
      set { __data["redirectUri"] = newValue }
    }

    /// Scope of the user like  READ_CONSUMERS INVOKE_GRAPH_QRY_B - it is used to sign up the account
    public var scope: String {
      get { __data["scope"] }
      set { __data["scope"] = newValue }
    }

    /// State - value used to maintain state between the request and the callback, it is used to sign up the account
    public var state: String {
      get { __data["state"] }
      set { __data["state"] = newValue }
    }

    /// Member device information - it is the source information, from where the request is coming. It is used to sign up the account
    public var deviceInformation: String {
      get { __data["deviceInformation"] }
      set { __data["deviceInformation"] = newValue }
    }

    /// Order Id, 'reservations' in API - it is used to link the order with the new account
    public var orderId: GraphQLNullable<String> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Start date of the reservation - it is used to link the order with the new account
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// Promotion Ids - it is used to link the promotions with the new account
    public var promotionIds: GraphQLNullable<[ID]> {
      get { __data["promotionIds"] }
      set { __data["promotionIds"] = newValue }
    }

    /// For enrollCustomerInline mutation needs to be performed for otp which was sent to phone
    public var otpValidationInput: GraphQLNullable<OtpValidationInput> {
      get { __data["otpValidationInput"] }
      set { __data["otpValidationInput"] = newValue }
    }

    /// Preferred language will be used when sending out email communications to the user
    public var preferredLanguage: GraphQLNullable<String> {
      get { __data["preferredLanguage"] }
      set { __data["preferredLanguage"] = newValue }
    }
  }

}