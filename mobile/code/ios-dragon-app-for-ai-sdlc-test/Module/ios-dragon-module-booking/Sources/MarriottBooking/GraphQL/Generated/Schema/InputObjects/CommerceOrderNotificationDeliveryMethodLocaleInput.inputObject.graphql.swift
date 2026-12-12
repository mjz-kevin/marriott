// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Locale that the notification should be sent with. (For example, en-US)
  struct CommerceOrderNotificationDeliveryMethodLocaleInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      countryCode: GraphQLNullable<String> = nil,
      languageCode: String
    ) {
      __data = InputDict([
        "countryCode": countryCode,
        "languageCode": languageCode
      ])
    }

    /// Code for the country (for example: US)
    public var countryCode: GraphQLNullable<String> {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Code for the language (for example: en)
    public var languageCode: String {
      get { __data["languageCode"] }
      set { __data["languageCode"] = newValue }
    }
  }

}