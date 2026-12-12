// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct PageNavigationBarBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment PageNavigationBarBlockFragment on CNCmsPageNavigationBarBlock { __typename items { __typename ...CampaignPageNavigationItemBlockFragment ...MarketingPageNavigationItemBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPageNavigationBarBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("items", [Item]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      PageNavigationBarBlockFragment.self
    ] }

    public var items: [Item]? { __data["items"] }

    public init(
      items: [Item]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsPageNavigationBarBlock.typename,
        "items": items._fieldData,
      ])
    }

    /// Item
    ///
    /// Parent Type: `CNCmsPageNavigationBarBlock_Items`
    public struct Item: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsPageNavigationBarBlock_Items }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsCampaignPageNavigationItemBlock.self),
        .inlineFragment(AsCNCmsMarketingPageNavigationItemBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PageNavigationBarBlockFragment.Item.self
      ] }

      public var asCNCmsCampaignPageNavigationItemBlock: AsCNCmsCampaignPageNavigationItemBlock? { _asInlineFragment() }
      public var asCNCmsMarketingPageNavigationItemBlock: AsCNCmsMarketingPageNavigationItemBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Item.AsCNCmsCampaignPageNavigationItemBlock
      ///
      /// Parent Type: `CNCmsCampaignPageNavigationItemBlock`
      public struct AsCNCmsCampaignPageNavigationItemBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = PageNavigationBarBlockFragment.Item
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCampaignPageNavigationItemBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(CampaignPageNavigationItemBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PageNavigationBarBlockFragment.Item.self,
          PageNavigationBarBlockFragment.Item.AsCNCmsCampaignPageNavigationItemBlock.self,
          CampaignPageNavigationItemBlockFragment.self
        ] }

        public var name: String? { __data["name"] }
        public var targetId: String? { __data["targetId"] }
        public var url: String? { __data["url"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var campaignPageNavigationItemBlockFragment: CampaignPageNavigationItemBlockFragment { _toFragment() }
        }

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

        public typealias Tracking = CampaignPageNavigationItemBlockFragment.Tracking
      }

      /// Item.AsCNCmsMarketingPageNavigationItemBlock
      ///
      /// Parent Type: `CNCmsMarketingPageNavigationItemBlock`
      public struct AsCNCmsMarketingPageNavigationItemBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = PageNavigationBarBlockFragment.Item
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPageNavigationItemBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MarketingPageNavigationItemBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PageNavigationBarBlockFragment.Item.self,
          PageNavigationBarBlockFragment.Item.AsCNCmsMarketingPageNavigationItemBlock.self,
          MarketingPageNavigationItemBlockFragment.self
        ] }

        public var name: String? { __data["name"] }
        public var targetId: String? { __data["targetId"] }
        public var page: Page? { __data["page"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var marketingPageNavigationItemBlockFragment: MarketingPageNavigationItemBlockFragment { _toFragment() }
        }

        public init(
          name: String? = nil,
          targetId: String? = nil,
          page: Page? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPageNavigationItemBlock.typename,
            "name": name,
            "targetId": targetId,
            "page": page._fieldData,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Page = MarketingPageNavigationItemBlockFragment.Page

        public typealias Tracking = MarketingPageNavigationItemBlockFragment.Tracking
      }
    }
  }

}