// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for device registration confirmation
  struct HotelOpsConfirmRegistrationStatusInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      isDeviceRegistered: Bool,
      type: GraphQLNullable<GraphQLEnum<HotelOpsRegistrationType>> = nil,
      registeredAt: GraphQLNullable<DateTime> = nil,
      duration: GraphQLNullable<Int32> = nil,
      status: HotelOpsRegistrationStatusInput
    ) {
      __data = InputDict([
        "isDeviceRegistered": isDeviceRegistered,
        "type": type,
        "registeredAt": registeredAt,
        "duration": duration,
        "status": status
      ])
    }

    /// Confirmation status of the device registration
    public var isDeviceRegistered: Bool {
      get { __data["isDeviceRegistered"] }
      set { __data["isDeviceRegistered"] = newValue }
    }

    /// Represents the type of the flow in which the registration is happening.
    public var type: GraphQLNullable<GraphQLEnum<HotelOpsRegistrationType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Date and time of device registration.
    public var registeredAt: GraphQLNullable<DateTime> {
      get { __data["registeredAt"] }
      set { __data["registeredAt"] = newValue }
    }

    /// The duration of the transaction in seconds.
    public var duration: GraphQLNullable<Int32> {
      get { __data["duration"] }
      set { __data["duration"] = newValue }
    }

    /// Details of the registration status
    public var status: HotelOpsRegistrationStatusInput {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }
  }

}