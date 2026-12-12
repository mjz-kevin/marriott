// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for updating digital key used information.
  struct HotelOpsUpdateDigitalKeyUsedInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservation: HotelOpsActiveStayReservationInput,
      vendor: HotelOpsDigitalAccessVendorInput,
      device: HotelOpsDeviceInput,
      customer: HotelOpsProfileInput,
      issuedAt: GraphQLNullable<DateTime> = nil,
      expiresAt: GraphQLNullable<DateTime> = nil,
      shareKeyToken: GraphQLNullable<String> = nil,
      transaction: HotelOpsTransactionInput,
      lock: GraphQLNullable<HotelOpsLockInput> = nil,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservation": reservation,
        "vendor": vendor,
        "device": device,
        "customer": customer,
        "issuedAt": issuedAt,
        "expiresAt": expiresAt,
        "shareKeyToken": shareKeyToken,
        "transaction": transaction,
        "lock": lock,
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

    /// Information of the guest profile
    public var customer: HotelOpsProfileInput {
      get { __data["customer"] }
      set { __data["customer"] = newValue }
    }

    /// Date and time of key issuance.
    public var issuedAt: GraphQLNullable<DateTime> {
      get { __data["issuedAt"] }
      set { __data["issuedAt"] = newValue }
    }

    /// The date and time when the digital key will expire.
    public var expiresAt: GraphQLNullable<DateTime> {
      get { __data["expiresAt"] }
      set { __data["expiresAt"] = newValue }
    }

    /// The generated token for sharing the digital key
    public var shareKeyToken: GraphQLNullable<String> {
      get { __data["shareKeyToken"] }
      set { __data["shareKeyToken"] = newValue }
    }

    /// The digital key usage event details
    public var transaction: HotelOpsTransactionInput {
      get { __data["transaction"] }
      set { __data["transaction"] = newValue }
    }

    /// The digital key used lock details
    public var lock: GraphQLNullable<HotelOpsLockInput> {
      get { __data["lock"] }
      set { __data["lock"] = newValue }
    }

    /// Source from where the information is provided
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}