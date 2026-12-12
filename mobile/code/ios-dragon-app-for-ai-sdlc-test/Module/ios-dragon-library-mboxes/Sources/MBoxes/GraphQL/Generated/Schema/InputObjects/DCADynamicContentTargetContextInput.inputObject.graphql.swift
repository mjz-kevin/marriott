// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetContextInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      channel: GraphQLEnum<DCADynamicContentTargetChannelInput>,
      mobilePlatform: GraphQLNullable<DCADynamicContentTargetMobilePlatformInput> = nil,
      userAgent: GraphQLNullable<String> = nil,
      address: GraphQLNullable<DCADynamicContentTargetAddressInput> = nil,
      browser: GraphQLNullable<DCADynamicContentTargetBrowserInput> = nil,
      application: GraphQLNullable<DCADynamicContentTargetApplicationInput> = nil,
      screen: GraphQLNullable<DCADynamicContentTargetScreenInput> = nil,
      window: GraphQLNullable<DCADynamicContentTargetWindowInput> = nil,
      timeOffsetInMinutes: GraphQLNullable<Double> = nil
    ) {
      __data = InputDict([
        "channel": channel,
        "mobilePlatform": mobilePlatform,
        "userAgent": userAgent,
        "address": address,
        "browser": browser,
        "application": application,
        "screen": screen,
        "window": window,
        "timeOffsetInMinutes": timeOffsetInMinutes
      ])
    }

    public var channel: GraphQLEnum<DCADynamicContentTargetChannelInput> {
      get { __data["channel"] }
      set { __data["channel"] = newValue }
    }

    /// Mobile platform information. Required if calling from the mobile channel.
    public var mobilePlatform: GraphQLNullable<DCADynamicContentTargetMobilePlatformInput> {
      get { __data["mobilePlatform"] }
      set { __data["mobilePlatform"] = newValue }
    }

    public var userAgent: GraphQLNullable<String> {
      get { __data["userAgent"] }
      set { __data["userAgent"] = newValue }
    }

    public var address: GraphQLNullable<DCADynamicContentTargetAddressInput> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    public var browser: GraphQLNullable<DCADynamicContentTargetBrowserInput> {
      get { __data["browser"] }
      set { __data["browser"] = newValue }
    }

    public var application: GraphQLNullable<DCADynamicContentTargetApplicationInput> {
      get { __data["application"] }
      set { __data["application"] = newValue }
    }

    public var screen: GraphQLNullable<DCADynamicContentTargetScreenInput> {
      get { __data["screen"] }
      set { __data["screen"] = newValue }
    }

    public var window: GraphQLNullable<DCADynamicContentTargetWindowInput> {
      get { __data["window"] }
      set { __data["window"] = newValue }
    }

    public var timeOffsetInMinutes: GraphQLNullable<Double> {
      get { __data["timeOffsetInMinutes"] }
      set { __data["timeOffsetInMinutes"] = newValue }
    }
  }

}