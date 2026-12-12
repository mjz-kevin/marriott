// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Order notification input parameters
  struct CommerceOrderNotificationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      deliveryMethods: GraphQLNullable<[CommerceOrderNotificationDeliveryMethodInput]> = nil,
      sendEmailNotifications: GraphQLNullable<Bool> = nil,
      sendSMSNotifications: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "deliveryMethods": deliveryMethods,
        "sendEmailNotifications": sendEmailNotifications,
        "sendSMSNotifications": sendSMSNotifications
      ])
    }

    /// Delivery method & address
    public var deliveryMethods: GraphQLNullable<[CommerceOrderNotificationDeliveryMethodInput]> {
      get { __data["deliveryMethods"] }
      set { __data["deliveryMethods"] = newValue }
    }

    /// Whether to send email notifications
    public var sendEmailNotifications: GraphQLNullable<Bool> {
      get { __data["sendEmailNotifications"] }
      set { __data["sendEmailNotifications"] = newValue }
    }

    /// Whether to send SMS notifications
    public var sendSMSNotifications: GraphQLNullable<Bool> {
      get { __data["sendSMSNotifications"] }
      set { __data["sendSMSNotifications"] = newValue }
    }
  }

}