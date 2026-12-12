// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for fetching or issuing device registration token details
  struct HotelOpsDeviceRegistrationTokenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      deviceId: ID,
      vendors: [GraphQLEnum<HotelOpsDigitalKeyVendorType>],
      propertyCode: String,
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "deviceId": deviceId,
        "vendors": vendors,
        "propertyCode": propertyCode,
        "source": source
      ])
    }

    /// Unique identifier for the guest device
    public var deviceId: ID {
      get { __data["deviceId"] }
      set { __data["deviceId"] = newValue }
    }

    /// Name of the lock vendor
    public var vendors: [GraphQLEnum<HotelOpsDigitalKeyVendorType>] {
      get { __data["vendors"] }
      set { __data["vendors"] = newValue }
    }

    /// Unique code assigned to the property
    public var propertyCode: String {
      get { __data["propertyCode"] }
      set { __data["propertyCode"] = newValue }
    }

    /// Source from where the information is provided
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}