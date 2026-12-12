// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Order notification delivery method input parameters
  struct CommerceOrderNotificationDeliveryMethodInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      deliveryMethod: GraphQLNullable<GraphQLEnum<CommerceOrderNotificationDeliveryMethodType>> = nil,
      locale: GraphQLNullable<CommerceOrderNotificationDeliveryMethodLocaleInput> = nil,
      recipients: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "deliveryMethod": deliveryMethod,
        "locale": locale,
        "recipients": recipients
      ])
    }

    /// Delivery method - text, email, etc.
    public var deliveryMethod: GraphQLNullable<GraphQLEnum<CommerceOrderNotificationDeliveryMethodType>> {
      get { __data["deliveryMethod"] }
      set { __data["deliveryMethod"] = newValue }
    }

    /// Locale that the notification should be sent with. (For example, en-US)
    public var locale: GraphQLNullable<CommerceOrderNotificationDeliveryMethodLocaleInput> {
      get { __data["locale"] }
      set { __data["locale"] = newValue }
    }

    /// List of contact information
    public var recipients: GraphQLNullable<[String?]> {
      get { __data["recipients"] }
      set { __data["recipients"] = newValue }
    }
  }

}