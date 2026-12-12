// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct CobrandCardBlockFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment CobrandCardBlockFragment on CNCmsCobrandCardBlock { __typename title body image { __typename ...MediaFragment } cta { __typename ...CobrandCardBlockCtaFragment } trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("title", String?.self),
      .field("body", String?.self),
      .field("image", Image?.self),
      .field("cta", Cta?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      CobrandCardBlockFragment.self
    ] }

    public var title: String? { __data["title"] }
    public var body: String? { __data["body"] }
    public var image: Image? { __data["image"] }
    public var cta: Cta? { __data["cta"] }
    public var trackings: [Tracking]? { __data["trackings"] }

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
        CobrandCardBlockFragment.Image.self,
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
    /// Parent Type: `CNCmsCobrandCardBlock_Cta`
    public struct Cta: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock_Cta }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(CobrandCardBlockCtaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        CobrandCardBlockFragment.Cta.self,
        CobrandCardBlockCtaFragment.self
      ] }

      public var text: String? { __data["text"] }
      public var target: String? { __data["target"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var cobrandCardBlockCtaFragment: CobrandCardBlockCtaFragment { _toFragment() }
      }

      public init(
        text: String? = nil,
        target: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock_Cta.typename,
          "text": text,
          "target": target,
        ])
      }
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsCobrandCardBlock_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsCobrandCardBlock_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        CobrandCardBlockFragment.Tracking.self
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

        public typealias RootEntityType = CobrandCardBlockFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          CobrandCardBlockFragment.Tracking.self,
          CobrandCardBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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