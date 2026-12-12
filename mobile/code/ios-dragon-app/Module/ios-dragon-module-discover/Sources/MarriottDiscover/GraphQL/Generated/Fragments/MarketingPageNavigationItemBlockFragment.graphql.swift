// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingPageNavigationItemBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingPageNavigationItemBlockFragment on CNCmsMarketingPageNavigationItemBlock { __typename name targetId page { __typename ...MarketingPageFragment } trackings { __typename ...PageTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPageNavigationItemBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("name", String?.self),
      .field("targetId", String?.self),
      .field("page", Page?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingPageNavigationItemBlockFragment.self
    ] }

    public var name: String? { __data["name"] }
    public var targetId: String? { __data["targetId"] }
    public var page: Page? { __data["page"] }
    public var trackings: [Tracking]? { __data["trackings"] }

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

    /// Page
    ///
    /// Parent Type: `CNCmsMarketingPage`
    public struct Page: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingPageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageNavigationItemBlockFragment.Page.self,
        MarketingPageFragment.self
      ] }

      public var sections: [Section]? { __data["sections"] }
      public var bottomSheet: BottomSheet? { __data["bottomSheet"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingPageFragment: MarketingPageFragment { _toFragment() }
      }

      public init(
        sections: [Section]? = nil,
        bottomSheet: BottomSheet? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage.typename,
          "sections": sections._fieldData,
          "bottomSheet": bottomSheet._fieldData,
        ])
      }

      public typealias Section = MarketingPageFragment.Section

      public typealias BottomSheet = MarketingPageFragment.BottomSheet
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsMarketingPageNavigationItemBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingPageNavigationItemBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsPageTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageNavigationItemBlockFragment.Tracking.self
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

        public typealias RootEntityType = MarketingPageNavigationItemBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(PageTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingPageNavigationItemBlockFragment.Tracking.self,
          MarketingPageNavigationItemBlockFragment.Tracking.AsCNCmsPageTrackingBlock.self,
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