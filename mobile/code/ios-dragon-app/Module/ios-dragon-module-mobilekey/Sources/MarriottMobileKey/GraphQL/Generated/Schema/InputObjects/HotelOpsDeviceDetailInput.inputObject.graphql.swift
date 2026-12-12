// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for guest used device details
  struct HotelOpsDeviceDetailInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<String> = nil,
      operatingSystem: GraphQLNullable<GraphQLEnum<HotelOpsDeviceOsType>> = nil,
      osVersion: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "type": type,
        "operatingSystem": operatingSystem,
        "osVersion": osVersion
      ])
    }

    /// Device type
    public var type: GraphQLNullable<String> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Device operating system
    public var operatingSystem: GraphQLNullable<GraphQLEnum<HotelOpsDeviceOsType>> {
      get { __data["operatingSystem"] }
      set { __data["operatingSystem"] = newValue }
    }

    /// Device operating system version
    public var osVersion: GraphQLNullable<String> {
      get { __data["osVersion"] }
      set { __data["osVersion"] = newValue }
    }
  }

}