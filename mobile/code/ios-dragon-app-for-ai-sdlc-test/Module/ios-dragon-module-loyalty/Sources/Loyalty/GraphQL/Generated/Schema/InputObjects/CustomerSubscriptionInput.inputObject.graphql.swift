// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerSubscriptionInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      subscribed: GraphQLNullable<Bool> = nil,
      type: GraphQLNullable<LookupInput> = nil,
      brand: GraphQLNullable<LookupInput> = nil,
      method: GraphQLNullable<LookupInput> = nil,
      deviceId: GraphQLNullable<String> = nil,
      guestServiceDeviceId: GraphQLNullable<String> = nil,
      deviceInfo: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "subscribed": subscribed,
        "type": type,
        "brand": brand,
        "method": method,
        "deviceId": deviceId,
        "guestServiceDeviceId": guestServiceDeviceId,
        "deviceInfo": deviceInfo
      ])
    }

    public var subscribed: GraphQLNullable<Bool> {
      get { __data["subscribed"] }
      set { __data["subscribed"] = newValue }
    }

    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    public var brand: GraphQLNullable<LookupInput> {
      get { __data["brand"] }
      set { __data["brand"] = newValue }
    }

    public var method: GraphQLNullable<LookupInput> {
      get { __data["method"] }
      set { __data["method"] = newValue }
    }

    public var deviceId: GraphQLNullable<String> {
      get { __data["deviceId"] }
      set { __data["deviceId"] = newValue }
    }

    public var guestServiceDeviceId: GraphQLNullable<String> {
      get { __data["guestServiceDeviceId"] }
      set { __data["guestServiceDeviceId"] = newValue }
    }

    public var deviceInfo: GraphQLNullable<String> {
      get { __data["deviceInfo"] }
      set { __data["deviceInfo"] = newValue }
    }
  }

}