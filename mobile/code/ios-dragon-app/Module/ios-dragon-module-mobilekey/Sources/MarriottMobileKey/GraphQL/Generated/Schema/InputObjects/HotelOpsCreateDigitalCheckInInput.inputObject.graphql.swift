// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input structure for the digital check in mutation
  struct HotelOpsCreateDigitalCheckInInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservations: [HotelOpsActiveStayReservationInput],
      guestDeviceId: GraphQLNullable<String> = nil,
      isDigitalKeyRequested: GraphQLNullable<Bool> = nil,
      currencyOption: GraphQLNullable<HotelOpsActiveStayCurrencyInput> = nil,
      estimatedArrivalTime: Time,
      departureTime: GraphQLNullable<Time> = nil,
      isHouseKeepingServiceRequested: GraphQLNullable<Bool> = nil,
      parkingOption: GraphQLNullable<HotelOpsActiveStayParkingInput> = nil,
      notificationPreferenceType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationPreferenceType>> = nil,
      communication: GraphQLNullable<HotelOpsActiveStayCommunicationInput> = nil,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservations": reservations,
        "guestDeviceId": guestDeviceId,
        "isDigitalKeyRequested": isDigitalKeyRequested,
        "currencyOption": currencyOption,
        "estimatedArrivalTime": estimatedArrivalTime,
        "departureTime": departureTime,
        "isHouseKeepingServiceRequested": isHouseKeepingServiceRequested,
        "parkingOption": parkingOption,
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

    /// Reservation details used for the check-in service
    public var reservations: [HotelOpsActiveStayReservationInput] {
      get { __data["reservations"] }
      set { __data["reservations"] = newValue }
    }

    /// Guest device id
    public var guestDeviceId: GraphQLNullable<String> {
      get { __data["guestDeviceId"] }
      set { __data["guestDeviceId"] = newValue }
    }

    /// Indicator if guest has requested for digital key
    public var isDigitalKeyRequested: GraphQLNullable<Bool> {
      get { __data["isDigitalKeyRequested"] }
      set { __data["isDigitalKeyRequested"] = newValue }
    }

    /// Currency option selected by guest
    public var currencyOption: GraphQLNullable<HotelOpsActiveStayCurrencyInput> {
      get { __data["currencyOption"] }
      set { __data["currencyOption"] = newValue }
    }

    /// Estimated time of arrival provided by the guest in the format of HH:MM:SS (example: 12:01:30)
    public var estimatedArrivalTime: Time {
      get { __data["estimatedArrivalTime"] }
      set { __data["estimatedArrivalTime"] = newValue }
    }

    /// Time of departure provided by the guest in the format of HH:MM:SS (example: 12:01:30)
    public var departureTime: GraphQLNullable<Time> {
      get { __data["departureTime"] }
      set { __data["departureTime"] = newValue }
    }

    /// Indicator if guest has opted for house keeping services
    public var isHouseKeepingServiceRequested: GraphQLNullable<Bool> {
      get { __data["isHouseKeepingServiceRequested"] }
      set { __data["isHouseKeepingServiceRequested"] = newValue }
    }

    /// Parking option selected by the guest
    public var parkingOption: GraphQLNullable<HotelOpsActiveStayParkingInput> {
      get { __data["parkingOption"] }
      set { __data["parkingOption"] = newValue }
    }

    /// Notification preference for guest digital transactions
    public var notificationPreferenceType: GraphQLNullable<GraphQLEnum<HotelOpsStayNotificationPreferenceType>> {
      get { __data["notificationPreferenceType"] }
      set { __data["notificationPreferenceType"] = newValue }
    }

    /// Guest communication details like email/phone which will be used to notify guest when their room is available
    public var communication: GraphQLNullable<HotelOpsActiveStayCommunicationInput> {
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