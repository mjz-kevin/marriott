// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct CampaignPageNavigationItemBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment CampaignPageNavigationItemBlockFragment on CNCmsCampaignPageNavigationItemBlock { __typename name targetId url trackings { __typename ...PageTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCampaignPageNavigationItemBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("name", String?.self),
      .field("targetId", String?.self),
      .field("url", String?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      CampaignPageNavigationItemBlockFragment.self
    ] }

    public var name: String? { __data["name"] }
    public var targetId: String? { __data["targetId"] }
    public var url: String? { __data["url"] }
    public var trackings: [Tracking]? { __data["trackings"] }

    public init(
      name: String? = nil,
      targetId: String? = nil,
      url: String? = nil,
      trackings: [Tracking]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsCampaignPageNavigationItemBlock.typename,
        "name": name,
        "targetId": targetId,
        "url": url,
        "trackings": trackings._fieldData,
      ])
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsCampaignPageNavigationItemBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsCampaignPageNavigationItemBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsPageTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        CampaignPageNavigationItemBlockFragment.Tracking.self
      ] }

      public var asCNCmsPageTrackingBlock: AsCNCmsPageTrackingBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Tracking.AsCNCmsPageTrackingBlock
      ///
      /// Parent Type: `CNCmsPageTrackingBlock`
      public struct AsCNCmsPageTrackingBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = CampaignPageNavigationItemBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(PageTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          CampaignPageNavigationItemBlockFragment.Tracking.self,
          CampaignPageNavigationItemBlockFragment.Tracking.AsCNCmsPageTrackingBlock.self,
          PageTrackingBlockFragment.self
        ] }

        public var pageName: String? { __data["pageName"] }
        public var id: String? { __data["id"] }
        public var blockName: String? { __data["blockName"] }
        public var blockType: String? { __data["blockType"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var pageTrackingBlockFragment: PageTrackingBlockFragment { _toFragment() }
        }

        public init(
          pageName: String? = nil,
          id: String? = nil,
          blockName: String? = nil,
          blockType: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock.typename,
            "pageName": pageName,
            "id": id,
            "blockName": blockName,
            "blockType": blockType,
          ])
        }
      }
    }
  }

}