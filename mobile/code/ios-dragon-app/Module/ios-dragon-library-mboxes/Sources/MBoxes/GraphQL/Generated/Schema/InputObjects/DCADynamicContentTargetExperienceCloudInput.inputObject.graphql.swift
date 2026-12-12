// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetExperienceCloudInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      audienceManager: GraphQLNullable<DCADynamicContentTargetAudienceManagerInput> = nil,
      analytics: GraphQLNullable<DCADynamicContentTargetAnalyticsInput> = nil
    ) {
      __data = InputDict([
        "audienceManager": audienceManager,
        "analytics": analytics
      ])
    }

    public var audienceManager: GraphQLNullable<DCADynamicContentTargetAudienceManagerInput> {
      get { __data["audienceManager"] }
      set { __data["audienceManager"] = newValue }
    }

    public var analytics: GraphQLNullable<DCADynamicContentTargetAnalyticsInput> {
      get { __data["analytics"] }
      set { __data["analytics"] = newValue }
    }
  }

}