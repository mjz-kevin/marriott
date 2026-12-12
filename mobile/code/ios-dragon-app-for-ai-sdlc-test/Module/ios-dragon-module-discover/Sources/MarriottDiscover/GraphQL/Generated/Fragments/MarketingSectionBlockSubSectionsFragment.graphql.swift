// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingSectionBlockSubSectionsFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingSectionBlockSubSectionsFragment on CNCmsMarketingSectionBlock_SubSections { __typename title cta { __typename ...MarketingSectionBlockSubSectionsCtaFragment } cardList { __typename ...PromotionCardBlockFragment ...HotelCardBlockFragment ...MiniCardBlockFragment ...VerticalCardBlockFragment ...CircularCardBlockFragment ...CobrandCardBlockFragment } trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("title", String?.self),
      .field("cta", Cta?.self),
      .field("cardList", [CardList]?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingSectionBlockSubSectionsFragment.self
    ] }

    public var title: String? { __data["title"] }
    public var cta: Cta? { __data["cta"] }
    public var cardList: [CardList]? { __data["cardList"] }
    public var trackings: [Tracking]? { __data["trackings"] }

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

    /// Cta
    ///
    /// Parent Type: `CNCmsMarketingSectionBlock_SubSections_Cta`
    public struct Cta: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections_Cta }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingSectionBlockSubSectionsCtaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockSubSectionsFragment.Cta.self,
        MarketingSectionBlockSubSectionsCtaFragment.self
      ] }

      public var text: String? { __data["text"] }
      public var target: String? { __data["target"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingSectionBlockSubSectionsCtaFragment: MarketingSectionBlockSubSectionsCtaFragment { _toFragment() }
      }

      public init(
        text: String? = nil,
        target: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections_Cta.typename,
          "text": text,
          "target": target,
        ])
      }
    }

    /// CardList
    ///
    /// Parent Type: `CNCmsMarketingSectionBlock_SubSections_CardList`
    public struct CardList: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingSectionBlock_SubSections_CardList }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsPromotionCardBlock.self),
        .inlineFragment(AsCNCmsHotelCardBlock.self),
        .inlineFragment(AsCNCmsMiniCardBlock.self),
        .inlineFragment(AsCNCmsVerticalCardBlock.self),
        .inlineFragment(AsCNCmsCircularCardBlock.self),
        .inlineFragment(AsCNCmsCobrandCardBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockSubSectionsFragment.CardList.self
      ] }

      public var asCNCmsPromotionCardBlock: AsCNCmsPromotionCardBlock? { _asInlineFragment() }
      public var asCNCmsHotelCardBlock: AsCNCmsHotelCardBlock? { _asInlineFragment() }
      public var asCNCmsMiniCardBlock: AsCNCmsMiniCardBlock? { _asInlineFragment() }
      public var asCNCmsVerticalCardBlock: AsCNCmsVerticalCardBlock? { _asInlineFragment() }
      public var asCNCmsCircularCardBlock: AsCNCmsCircularCardBlock? { _asInlineFragment() }
      public var asCNCmsCobrandCardBlock: AsCNCmsCobrandCardBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// CardList.AsCNCmsPromotionCardBlock
      ///
      /// Parent Type: `CNCmsPromotionCardBlock`
      public struct AsCNCmsPromotionCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(PromotionCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsPromotionCardBlock.self,
          PromotionCardBlockFragment.self
        ] }

        public var tags: [Tag]? { __data["tags"] }
        public var overline: String? { __data["overline"] }
        public var title: String? { __data["title"] }
        public var body: String? { __data["body"] }
        public var image: Image? { __data["image"] }
        public var target: String? { __data["target"] }
        public var ctas: [Cta]? { __data["ctas"] }
        public var loyaltyStripInd: Bool? { __data["loyaltyStripInd"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var promotionCardBlockFragment: PromotionCardBlockFragment { _toFragment() }
        }

        public init(
          tags: [Tag]? = nil,
          overline: String? = nil,
          title: String? = nil,
          body: String? = nil,
          image: Image? = nil,
          target: String? = nil,
          ctas: [Cta]? = nil,
          loyaltyStripInd: Bool? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock.typename,
            "tags": tags._fieldData,
            "overline": overline,
            "title": title,
            "body": body,
            "image": image._fieldData,
            "target": target,
            "ctas": ctas._fieldData,
            "loyaltyStripInd": loyaltyStripInd,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Tag = PromotionCardBlockFragment.Tag

        public typealias Image = PromotionCardBlockFragment.Image

        public typealias Cta = PromotionCardBlockFragment.Cta

        public typealias Tracking = PromotionCardBlockFragment.Tracking
      }

      /// CardList.AsCNCmsHotelCardBlock
      ///
      /// Parent Type: `CNCmsHotelCardBlock`
      public struct AsCNCmsHotelCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHotelCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(HotelCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsHotelCardBlock.self,
          HotelCardBlockFragment.self
        ] }

        public var hotelCodes: [HotelCode]? { __data["hotelCodes"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var hotelCardBlockFragment: HotelCardBlockFragment { _toFragment() }
        }

        public init(
          hotelCodes: [HotelCode]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsHotelCardBlock.typename,
            "hotelCodes": hotelCodes._fieldData,
          ])
        }

        public typealias HotelCode = HotelCardBlockFragment.HotelCode
      }

      /// CardList.AsCNCmsMiniCardBlock
      ///
      /// Parent Type: `CNCmsMiniCardBlock`
      public struct AsCNCmsMiniCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMiniCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MiniCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsMiniCardBlock.self,
          MiniCardBlockFragment.self
        ] }

        public var style: GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_style>? { __data["style"] }
        public var icon: Icon? { __data["icon"] }
        public var title: String? { __data["title"] }
        public var body: String? { __data["body"] }
        public var miniCardTarget: MiniCardTarget? { __data["miniCardTarget"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var miniCardBlockFragment: MiniCardBlockFragment { _toFragment() }
        }

        public init(
          style: GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_style>? = nil,
          icon: Icon? = nil,
          title: String? = nil,
          body: String? = nil,
          miniCardTarget: MiniCardTarget? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsMiniCardBlock.typename,
            "style": style,
            "icon": icon._fieldData,
            "title": title,
            "body": body,
            "miniCardTarget": miniCardTarget._fieldData,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Icon = MiniCardBlockFragment.Icon

        public typealias MiniCardTarget = MiniCardBlockFragment.MiniCardTarget

        public typealias Tracking = MiniCardBlockFragment.Tracking
      }

      /// CardList.AsCNCmsVerticalCardBlock
      ///
      /// Parent Type: `CNCmsVerticalCardBlock`
      public struct AsCNCmsVerticalCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsVerticalCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(VerticalCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsVerticalCardBlock.self,
          VerticalCardBlockFragment.self
        ] }

        public var tags: [Tag]? { __data["tags"] }
        public var image: Image? { __data["image"] }
        public var overline: String? { __data["overline"] }
        public var title: String? { __data["title"] }
        public var target: String? { __data["target"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var verticalCardBlockFragment: VerticalCardBlockFragment { _toFragment() }
        }

        public init(
          tags: [Tag]? = nil,
          image: Image? = nil,
          overline: String? = nil,
          title: String? = nil,
          target: String? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsVerticalCardBlock.typename,
            "tags": tags._fieldData,
            "image": image._fieldData,
            "overline": overline,
            "title": title,
            "target": target,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Tag = VerticalCardBlockFragment.Tag

        public typealias Image = VerticalCardBlockFragment.Image

        public typealias Tracking = VerticalCardBlockFragment.Tracking
      }

      /// CardList.AsCNCmsCircularCardBlock
      ///
      /// Parent Type: `CNCmsCircularCardBlock`
      public struct AsCNCmsCircularCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCircularCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(CircularCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCircularCardBlock.self,
          CircularCardBlockFragment.self
        ] }

        public var icon: Icon? { __data["icon"] }
        public var image: Image? { __data["image"] }
        public var overline: String? { __data["overline"] }
        public var title: String? { __data["title"] }
        public var target: String? { __data["target"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var circularCardBlockFragment: CircularCardBlockFragment { _toFragment() }
        }

        public init(
          icon: Icon? = nil,
          image: Image? = nil,
          overline: String? = nil,
          title: String? = nil,
          target: String? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsCircularCardBlock.typename,
            "icon": icon._fieldData,
            "image": image._fieldData,
            "overline": overline,
            "title": title,
            "target": target,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Icon = CircularCardBlockFragment.Icon

        public typealias Image = CircularCardBlockFragment.Image

        public typealias Tracking = CircularCardBlockFragment.Tracking
      }

      /// CardList.AsCNCmsCobrandCardBlock
      ///
      /// Parent Type: `CNCmsCobrandCardBlock`
      public struct AsCNCmsCobrandCardBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.CardList
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(CobrandCardBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.CardList.self,
          MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCobrandCardBlock.self,
          CobrandCardBlockFragment.self
        ] }

        public var title: String? { __data["title"] }
        public var body: String? { __data["body"] }
        public var image: Image? { __data["image"] }
        public var cta: Cta? { __data["cta"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var cobrandCardBlockFragment: CobrandCardBlockFragment { _toFragment() }
        }

        public init(
          title: String? = nil,
          body: String? = nil,
          image: Image? = nil,
          cta: Cta? = nil,
          trackings: [Tracking]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock.typename,
            "title": title,
            "body": body,
            "image": image._fieldData,
            "cta": cta._fieldData,
            "trackings": trackings._fieldData,
          ])
        }

        public typealias Image = CobrandCardBlockFragment.Image

        public typealias Cta = CobrandCardBlockFragment.Cta

        public typealias Tracking = CobrandCardBlockFragment.Tracking
      }
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsMarketingSectionBlock_SubSections_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingSectionBlock_SubSections_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingSectionBlockSubSectionsFragment.Tracking.self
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

        public typealias RootEntityType = MarketingSectionBlockSubSectionsFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingSectionBlockSubSectionsFragment.Tracking.self,
          MarketingSectionBlockSubSectionsFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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