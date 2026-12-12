// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct VerticalCardBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment VerticalCardBlockFragment on CNCmsVerticalCardBlock { __typename tags { __typename ...RegularTagBlockFragment } image { __typename ...MediaFragment } overline title target trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsVerticalCardBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("tags", [Tag]?.self),
      .field("image", Image?.self),
      .field("overline", String?.self),
      .field("title", String?.self),
      .field("target", String?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      VerticalCardBlockFragment.self
    ] }

    public var tags: [Tag]? { __data["tags"] }
    public var image: Image? { __data["image"] }
    public var overline: String? { __data["overline"] }
    public var title: String? { __data["title"] }
    public var target: String? { __data["target"] }
    public var trackings: [Tracking]? { __data["trackings"] }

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

    /// Tag
    ///
    /// Parent Type: `CNCmsVerticalCardBlock_Tags`
    public struct Tag: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsVerticalCardBlock_Tags }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsRegularTagBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        VerticalCardBlockFragment.Tag.self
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

        public typealias RootEntityType = VerticalCardBlockFragment.Tag
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsRegularTagBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(RegularTagBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          VerticalCardBlockFragment.Tag.self,
          VerticalCardBlockFragment.Tag.AsCNCmsRegularTagBlock.self,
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
        VerticalCardBlockFragment.Image.self,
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

    /// Tracking
    ///
    /// Parent Type: `CNCmsVerticalCardBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsVerticalCardBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        VerticalCardBlockFragment.Tracking.self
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

        public typealias RootEntityType = VerticalCardBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          VerticalCardBlockFragment.Tracking.self,
          VerticalCardBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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