// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct PromotionCardBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment PromotionCardBlockFragment on CNCmsPromotionCardBlock { __typename tags { __typename ...RegularTagBlockFragment ...PointsPerNightTagBlockFragment ...AuctionQualifierTagBlockFragment } overline title body image { __typename ...MediaFragment } target ctas { __typename ...PromotionCardBlockCtasFragment } loyaltyStripInd trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("tags", [Tag]?.self),
      .field("overline", String?.self),
      .field("title", String?.self),
      .field("body", String?.self),
      .field("image", Image?.self),
      .field("target", String?.self),
      .field("ctas", [Cta]?.self),
      .field("loyaltyStripInd", Bool?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Tag
    ///
    /// Parent Type: `CNCmsPromotionCardBlock_Tags`
    public struct Tag: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsPromotionCardBlock_Tags }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsRegularTagBlock.self),
        .inlineFragment(AsCNCmsPointsPerNightTagBlock.self),
        .inlineFragment(AsCNCmsAuctionQualifierTagBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PromotionCardBlockFragment.Tag.self
      ] }

      public var asCNCmsRegularTagBlock: AsCNCmsRegularTagBlock? { _asInlineFragment() }
      public var asCNCmsPointsPerNightTagBlock: AsCNCmsPointsPerNightTagBlock? { _asInlineFragment() }
      public var asCNCmsAuctionQualifierTagBlock: AsCNCmsAuctionQualifierTagBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Tag.AsCNCmsRegularTagBlock
      ///
      /// Parent Type: `CNCmsRegularTagBlock`
      public struct AsCNCmsRegularTagBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = PromotionCardBlockFragment.Tag
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsRegularTagBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(RegularTagBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PromotionCardBlockFragment.Tag.self,
          PromotionCardBlockFragment.Tag.AsCNCmsRegularTagBlock.self,
          RegularTagBlockFragment.self
        ] }

        public var icon: Icon? { __data["icon"] }
        public var text: String? { __data["text"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var regularTagBlockFragment: RegularTagBlockFragment { _toFragment() }
        }

        public init(
          icon: Icon? = nil,
          text: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsRegularTagBlock.typename,
            "icon": icon._fieldData,
            "text": text,
          ])
        }

        public typealias Icon = RegularTagBlockFragment.Icon
      }

      /// Tag.AsCNCmsPointsPerNightTagBlock
      ///
      /// Parent Type: `CNCmsPointsPerNightTagBlock`
      public struct AsCNCmsPointsPerNightTagBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = PromotionCardBlockFragment.Tag
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPointsPerNightTagBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(PointsPerNightTagBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PromotionCardBlockFragment.Tag.self,
          PromotionCardBlockFragment.Tag.AsCNCmsPointsPerNightTagBlock.self,
          PointsPerNightTagBlockFragment.self
        ] }

        public var icon: Icon? { __data["icon"] }
        public var pointsPerNight: Double? { __data["pointsPerNight"] }
        public var id: String? { __data["id"] }
        public var blockName: String? { __data["blockName"] }
        public var blockType: String? { __data["blockType"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var pointsPerNightTagBlockFragment: PointsPerNightTagBlockFragment { _toFragment() }
        }

        public init(
          icon: Icon? = nil,
          pointsPerNight: Double? = nil,
          id: String? = nil,
          blockName: String? = nil,
          blockType: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsPointsPerNightTagBlock.typename,
            "icon": icon._fieldData,
            "pointsPerNight": pointsPerNight,
            "id": id,
            "blockName": blockName,
            "blockType": blockType,
          ])
        }

        public typealias Icon = PointsPerNightTagBlockFragment.Icon
      }

      /// Tag.AsCNCmsAuctionQualifierTagBlock
      ///
      /// Parent Type: `CNCmsAuctionQualifierTagBlock`
      public struct AsCNCmsAuctionQualifierTagBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = PromotionCardBlockFragment.Tag
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsAuctionQualifierTagBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(AuctionQualifierTagBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PromotionCardBlockFragment.Tag.self,
          PromotionCardBlockFragment.Tag.AsCNCmsAuctionQualifierTagBlock.self,
          AuctionQualifierTagBlockFragment.self
        ] }

        public var icon: Icon? { __data["icon"] }
        public var entryPoints: Double? { __data["entryPoints"] }
        public var id: String? { __data["id"] }
        public var blockName: String? { __data["blockName"] }
        public var blockType: String? { __data["blockType"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var auctionQualifierTagBlockFragment: AuctionQualifierTagBlockFragment { _toFragment() }
        }

        public init(
          icon: Icon? = nil,
          entryPoints: Double? = nil,
          id: String? = nil,
          blockName: String? = nil,
          blockType: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsAuctionQualifierTagBlock.typename,
            "icon": icon._fieldData,
            "entryPoints": entryPoints,
            "id": id,
            "blockName": blockName,
            "blockType": blockType,
          ])
        }

        public typealias Icon = AuctionQualifierTagBlockFragment.Icon
      }
    }

    /// Image
    ///
    /// Parent Type: `CNCmsMedia`
    public struct Image: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMedia }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MediaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PromotionCardBlockFragment.Image.self,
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

    /// Cta
    ///
    /// Parent Type: `CNCmsPromotionCardBlock_Ctas`
    public struct Cta: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock_Ctas }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(PromotionCardBlockCtasFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PromotionCardBlockFragment.Cta.self,
        PromotionCardBlockCtasFragment.self
      ] }

      public var text: String? { __data["text"] }
      public var target: String? { __data["target"] }
      public var id: String? { __data["id"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var promotionCardBlockCtasFragment: PromotionCardBlockCtasFragment { _toFragment() }
      }

      public init(
        text: String? = nil,
        target: String? = nil,
        id: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock_Ctas.typename,
          "text": text,
          "target": target,
          "id": id,
        ])
      }
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsPromotionCardBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsPromotionCardBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        PromotionCardBlockFragment.Tracking.self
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

        public typealias RootEntityType = PromotionCardBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          PromotionCardBlockFragment.Tracking.self,
          PromotionCardBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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