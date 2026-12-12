// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetMobilePlatformInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      platformType: GraphQLEnum<DCADynamicContentTargetPlatformTypeInput>,
      deviceType: GraphQLEnum<DCADynamicContentPlatformTargetDeviceTypeInput>,
      deviceName: GraphQLNullable<String> = nil,
      version: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "platformType": platformType,
        "deviceType": deviceType,
        "deviceName": deviceName,
        "version": version
      ])
    }

    public var platformType: GraphQLEnum<DCADynamicContentTargetPlatformTypeInput> {
      get { __data["platformType"] }
      set { __data["platformType"] = newValue }
    }

    public var deviceType: GraphQLEnum<DCADynamicContentPlatformTargetDeviceTypeInput> {
      get { __data["deviceType"] }
      set { __data["deviceType"] = newValue }
    }

    public var deviceName: GraphQLNullable<String> {
      get { __data["deviceName"] }
      set { __data["deviceName"] = newValue }
    }

    public var version: GraphQLNullable<String> {
      get { __data["version"] }
      set { __data["version"] = newValue }
    }
  }

}