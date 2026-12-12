// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for guest used device for digital transaction
  struct HotelOpsDeviceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      detail: GraphQLNullable<HotelOpsDeviceDetailInput> = nil,
      app: GraphQLNullable<HotelOpsApplicationInput> = nil
    ) {
      __data = InputDict([
        "id": id,
        "detail": detail,
        "app": app
      ])
    }

    /// Unique id of the guest device
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Guest Device details
    public var detail: GraphQLNullable<HotelOpsDeviceDetailInput> {
      get { __data["detail"] }
      set { __data["detail"] = newValue }
    }

    /// Bonvoy app details installed on the guest device
    public var app: GraphQLNullable<HotelOpsApplicationInput> {
      get { __data["app"] }
      set { __data["app"] = newValue }
    }
  }

}