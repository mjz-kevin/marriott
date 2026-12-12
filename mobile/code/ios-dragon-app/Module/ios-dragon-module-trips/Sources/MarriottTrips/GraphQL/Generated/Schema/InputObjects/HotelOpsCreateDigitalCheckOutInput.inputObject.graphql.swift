// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Input for the digital check out mutation
  struct HotelOpsCreateDigitalCheckOutInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservations: [HotelOpsActiveStayReservationInput],
      guestDeviceId: GraphQLNullable<String> = nil,
      currencyOption: GraphQLNullable<HotelOpsActiveStayCurrencyInput> = nil,
      departureTime: GraphQLNullable<Time> = nil,
      notificationType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationType>> = nil,
      notificationPreferenceType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationPreferenceType>> = nil,
      communication: GraphQLNullable<HotelOpsCheckOutCommunicationInput> = nil,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservations": reservations,
        "guestDeviceId": guestDeviceId,
        "currencyOption": currencyOption,
        "departureTime": departureTime,
        "notificationType": notificationType,
        "notificationPreferenceType": notificationPreferenceType,
        "communication": communication,
        "source": source
      ])
    }

    /// Reservation confirmation number/order id
    public var orderId: GraphQLNullable<ID> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Reservation details
    public var reservations: [HotelOpsActiveStayReservationInput] {
      get { __data["reservations"] }
      set { __data["reservations"] = newValue }
    }

    /// Guest device id
    public var guestDeviceId: GraphQLNullable<String> {
      get { __data["guestDeviceId"] }
      set { __data["guestDeviceId"] = newValue }
    }

    /// Currency option selected by guest
    public var currencyOption: GraphQLNullable<HotelOpsActiveStayCurrencyInput> {
      get { __data["currencyOption"] }
      set { __data["currencyOption"] = newValue }
    }

    /// Time of departure selected by the guest in the format of HH:MM:SS (example: 12:01:30)
    public var departureTime: GraphQLNullable<Time> {
      get { __data["departureTime"] }
      set { __data["departureTime"] = newValue }
    }

    /// This indicates guest digital transactions notification type
    public var notificationType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationType>> {
      get { __data["notificationType"] }
      set { __data["notificationType"] = newValue }
    }

    /// Notification preference for guest digital transactions
    public var notificationPreferenceType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationPreferenceType>> {
      get { __data["notificationPreferenceType"] }
      set { __data["notificationPreferenceType"] = newValue }
    }

    /// Guest communication details like email/phone
    public var communication: GraphQLNullable<HotelOpsCheckOutCommunicationInput> {
      get { __data["communication"] }
      set { __data["communication"] = newValue }
    }

    /// Source from where the information is provided
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}