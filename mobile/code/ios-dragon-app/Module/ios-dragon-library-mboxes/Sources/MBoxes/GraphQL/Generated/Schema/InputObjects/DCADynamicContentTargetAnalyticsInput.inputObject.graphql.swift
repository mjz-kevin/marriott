// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetAnalyticsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      supplementalDataId: GraphQLNullable<String> = nil,
      trackingServer: GraphQLNullable<String> = nil,
      trackingServerSecure: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "supplementalDataId": supplementalDataId,
        "trackingServer": trackingServer,
        "trackingServerSecure": trackingServerSecure
      ])
    }

    public var supplementalDataId: GraphQLNullable<String> {
      get { __data["supplementalDataId"] }
      set { __data["supplementalDataId"] = newValue }
    }

    public var trackingServer: GraphQLNullable<String> {
      get { __data["trackingServer"] }
      set { __data["trackingServer"] = newValue }
    }

    public var trackingServerSecure: GraphQLNullable<String> {
      get { __data["trackingServerSecure"] }
      set { __data["trackingServerSecure"] = newValue }
    }
  }

}