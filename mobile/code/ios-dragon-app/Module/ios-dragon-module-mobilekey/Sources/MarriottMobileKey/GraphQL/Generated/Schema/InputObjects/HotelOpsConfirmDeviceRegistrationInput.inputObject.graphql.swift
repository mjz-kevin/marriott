// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for confirming device registration status
  struct HotelOpsConfirmDeviceRegistrationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservation: HotelOpsActiveStayReservationInput,
      vendor: HotelOpsDigitalAccessVendorInput,
      device: HotelOpsDeviceInput,
      token: GraphQLNullable<String> = nil,
      customer: HotelOpsProfileInput,
      registration: HotelOpsConfirmRegistrationStatusInput,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservation": reservation,
        "vendor": vendor,
        "device": device,
        "token": token,
        "customer": customer,
        "registration": registration,
        "source": source
      ])
    }

    /// The unique order identifier. Acts as parent Id for multi-room reservations.
    public var orderId: GraphQLNullable<ID> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Details of the active stay reservation
    public var reservation: HotelOpsActiveStayReservationInput {
      get { __data["reservation"] }
      set { __data["reservation"] = newValue }
    }

    /// Details of vendor providing the digital key
    public var vendor: HotelOpsDigitalAccessVendorInput {
      get { __data["vendor"] }
      set { __data["vendor"] = newValue }
    }

    /// Details of the guest device
    public var device: HotelOpsDeviceInput {
      get { __data["device"] }
      set { __data["device"] = newValue }
    }

    /// The generated digital key token for the device
    public var token: GraphQLNullable<String> {
      get { __data["token"] }
      set { __data["token"] = newValue }
    }

    /// Information of the guest profile
    public var customer: HotelOpsProfileInput {
      get { __data["customer"] }
      set { __data["customer"] = newValue }
    }

    /// Confirmation status details of the device registration
    public var registration: HotelOpsConfirmRegistrationStatusInput {
      get { __data["registration"] }
      set { __data["registration"] = newValue }
    }

    /// Source from where the information is provided
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}