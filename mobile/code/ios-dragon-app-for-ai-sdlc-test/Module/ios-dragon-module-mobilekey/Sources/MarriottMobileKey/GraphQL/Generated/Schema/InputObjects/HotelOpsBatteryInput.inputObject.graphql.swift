// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input type represents the details of a lock's battery.
  struct HotelOpsBatteryInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      status: GraphQLNullable<String> = nil,
      voltage: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "status": status,
        "voltage": voltage
      ])
    }

    /// The status of the battery.
    public var status: GraphQLNullable<String> {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }

    /// The voltage of the battery.
    public var voltage: GraphQLNullable<String> {
      get { __data["voltage"] }
      set { __data["voltage"] = newValue }
    }
  }

}