// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct HeroBannerBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment HeroBannerBlockFragment on CNCmsHeroBannerBlock { __typename tags { __typename ...RegularTagBlockFragment } title body image { __typename ...MediaFragment } cta { __typename ...HeroBannerBlockCtaFragment } target endDateTime trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("tags", [Tag]?.self),
      .field("title", String?.self),
      .field("body", String?.self),
      .field("image", Image?.self),
      .field("cta", Cta?.self),
      .field("target", String?.self),
      .field("endDateTime", DiscoverUXLGraph.DateTime?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      HeroBannerBlockFragment.self
    ] }

    public var tags: [Tag]? { __data["tags"] }
    public var title: String? { __data["title"] }
    public var body: String? { __data["body"] }
    public var image: Image? { __data["image"] }
    public var cta: Cta? { __data["cta"] }
    public var target: String? { __data["target"] }
    public var endDateTime: DiscoverUXLGraph.DateTime? { __data["endDateTime"] }
    public var trackings: [Tracking]? { __data["trackings"] }

    public init(
      tags: [Tag]? = nil,
      title: String? = nil,
      body: String? = nil,
      image: Image? = nil,
      cta: Cta? = nil,
      target: String? = nil,
      endDateTime: DiscoverUXLGraph.DateTime? = nil,
      trackings: [Tracking]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock.typename,
        "tags": tags._fieldData,
        "title": title,
        "body": body,
        "image": image._fieldData,
        "cta": cta._fieldData,
        "target": target,
        "endDateTime": endDateTime,
        "trackings": trackings._fieldData,
      ])
    }

    /// Tag
    ///
    /// Parent Type: `CNCmsHeroBannerBlock_Tags`
    public struct Tag: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsHeroBannerBlock_Tags }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsRegularTagBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HeroBannerBlockFragment.Tag.self
      ] }

      public var asCNCmsRegularTagBlock: AsCNCmsRegularTagBlock? { _asInlineFragment() }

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

        public typealias RootEntityType = HeroBannerBlockFragment.Tag
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsRegularTagBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(RegularTagBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          HeroBannerBlockFragment.Tag.self,
          HeroBannerBlockFragment.Tag.AsCNCmsRegularTagBlock.self,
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
        HeroBannerBlockFragment.Image.self,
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
    /// Parent Type: `CNCmsHeroBannerBlock_Cta`
    public struct Cta: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock_Cta }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(HeroBannerBlockCtaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HeroBannerBlockFragment.Cta.self,
        HeroBannerBlockCtaFragment.self
      ] }

      public var text: String? { __data["text"] }
      public var target: String? { __data["target"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var heroBannerBlockCtaFragment: HeroBannerBlockCtaFragment { _toFragment() }
      }

      public init(
        text: String? = nil,
        target: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock_Cta.typename,
          "text": text,
          "target": target,
        ])
      }
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsHeroBannerBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsHeroBannerBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        HeroBannerBlockFragment.Tracking.self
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

        public typealias RootEntityType = HeroBannerBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          HeroBannerBlockFragment.Tracking.self,
          HeroBannerBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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