// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingSectionBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingSectionBlockFragment on CNCmsMarketingSectionBlock { __typename icon { __typename ...MediaFragment } title description subSections { __typename ...MarketingSectionBlockSubSectionsFragment } trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("icon", Icon?.self),
      .field("title", String?.self),
      .field("description", String?.self),
      .field("subSections", [SubSection]?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingSectionBlockFragment.self
    ] }

    public var icon: Icon? { __data["icon"] }
    public var title: String? { __data["title"] }
    public var description: String? { __data["description"] }
    public var subSections: [SubSection]? { __data["subSections"] }
    public var trackings: [Tracking]? { __data["trackings"] }

    public init(
      icon: Icon? = nil,
      title: String? = nil,
      description: String? = nil,
      subSections: [SubSection]? = nil,
      trackings: [Tracking]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock.typename,
        "icon": icon._fieldData,
        "title": title,
        "description": description,
        "subSections": subSections._fieldData,
        "trackings": trackings._fieldData,
      ])
    }

    /// Icon
    ///
    /// Parent Type: `CNCmsMedia`
    public struct Icon: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMedia }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MediaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockFragment.Icon.self,
        MediaFragment.self
      ] }

      public var url: String? { __data["url"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var mediaFragment: MediaFragment { _toFragment() }
      }

      public init(
        url: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMedia.typename,
          "url": url,
        ])
      }
    }

    /// SubSection
    ///
    /// Parent Type: `CNCmsMarketingSectionBlock_SubSections`
    public struct SubSection: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingSectionBlockSubSectionsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockFragment.SubSection.self,
        MarketingSectionBlockSubSectionsFragment.self
      ] }

      public var title: String? { __data["title"] }
      public var cta: Cta? { __data["cta"] }
      public var cardList: [CardList]? { __data["cardList"] }
      public var trackings: [Tracking]? { __data["trackings"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingSectionBlockSubSectionsFragment: MarketingSectionBlockSubSectionsFragment { _toFragment() }
      }

      public init(
        title: String? = nil,
        cta: Cta? = nil,
        cardList: [CardList]? = nil,
        trackings: [Tracking]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections.typename,
          "title": title,
          "cta": cta._fieldData,
          "cardList": cardList._fieldData,
          "trackings": trackings._fieldData,
        ])
      }

      public typealias Cta = MarketingSectionBlockSubSectionsFragment.Cta

      public typealias CardList = MarketingSectionBlockSubSectionsFragment.CardList

      public typealias Tracking = MarketingSectionBlockSubSectionsFragment.Tracking
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsMarketingSectionBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingSectionBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockFragment.Tracking.self
      ] }

      public var asCNCmsMerchandiseTrackingBlock: AsCNCmsMerchandiseTrackingBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Tracking.AsCNCmsMerchandiseTrackingBlock
      ///
      /// Parent Type: `CNCmsMerchandiseTrackingBlock`
      public struct AsCNCmsMerchandiseTrackingBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockFragment.Tracking.self,
          MarketingSectionBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
          MerchandiseTrackingBlockFragment.self
        ] }

        public var lane: String? { __data["lane"] }
        public var type: String? { __data["type"] }
        public var msg: String? { __data["msg"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var merchandiseTrackingBlockFragment: MerchandiseTrackingBlockFragment { _toFragment() }
        }

        public init(
          lane: String? = nil,
          type: String? = nil,
          msg: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock.typename,
            "lane": lane,
            "type": type,
            "msg": msg,
          ])
        }
      }
    }
  }

}