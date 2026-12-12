// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for fetching or issuing device registration token details
  struct HotelOpsCreateDigitalKeyInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservation: HotelOpsActiveStayReservationInput,
      customer: HotelOpsCreateDigitalKeyProfileInput,
      vendor: HotelOpsCreateDigitalKeyDigitalAccessVendorInput,
      device: HotelOpsCreateDigitalKeyDeviceInput,
      isTermsAndConditionsAccepted: Bool,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservation": reservation,
        "customer": customer,
        "vendor": vendor,
        "device": device,
        "isTermsAndConditionsAccepted": isTermsAndConditionsAccepted,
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

    /// Information of the guest profile
    public var customer: HotelOpsCreateDigitalKeyProfileInput {
      get { __data["customer"] }
      set { __data["customer"] = newValue }
    }

    /// Details of vendor providing the digital key
    public var vendor: HotelOpsCreateDigitalKeyDigitalAccessVendorInput {
      get { __data["vendor"] }
      set { __data["vendor"] = newValue }
    }

    /// Details of the guest device
    public var device: HotelOpsCreateDigitalKeyDeviceInput {
      get { __data["device"] }
      set { __data["device"] = newValue }
    }

    /// Indicator if the user has accepted the terms and conditions for sharing email address
    public var isTermsAndConditionsAccepted: Bool {
      get { __data["isTermsAndConditionsAccepted"] }
      set { __data["isTermsAndConditionsAccepted"] = newValue }
    }

    /// Source from where the information is provided
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}