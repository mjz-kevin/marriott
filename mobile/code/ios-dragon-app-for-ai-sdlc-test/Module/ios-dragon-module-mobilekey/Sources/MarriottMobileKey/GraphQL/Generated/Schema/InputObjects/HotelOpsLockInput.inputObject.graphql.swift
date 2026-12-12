// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input type represents the details of a lock.
  struct HotelOpsLockInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      firmwareVersion: GraphQLNullable<String> = nil,
      battery: GraphQLNullable<HotelOpsBatteryInput> = nil,
      roomNumber: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "id": id,
        "firmwareVersion": firmwareVersion,
        "battery": battery,
        "roomNumber": roomNumber
      ])
    }

    /// The unique identifier of the lock.
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// The firmware version of the lock.
    public var firmwareVersion: GraphQLNullable<String> {
      get { __data["firmwareVersion"] }
      set { __data["firmwareVersion"] = newValue }
    }

    /// The battery details of the lock.
    public var battery: GraphQLNullable<HotelOpsBatteryInput> {
      get { __data["battery"] }
      set { __data["battery"] = newValue }
    }

    /// The room number to associate with the lock.
    public var roomNumber: GraphQLNullable<String> {
      get { __data["roomNumber"] }
      set { __data["roomNumber"] = newValue }
    }
  }

}