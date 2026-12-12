// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct LoyaltyPageFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment LoyaltyPageFragment on CNCmsLoyaltyPage { __typename carousel { __typename items { __typename ...HeroBannerBlockFragment } } sections { __typename ...PageNavigationBarBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsLoyaltyPage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("carousel", Carousel?.self),
      .field("sections", [Section]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      LoyaltyPageFragment.self
    ] }

    public var carousel: Carousel? { __data["carousel"] }
    public var sections: [Section]? { __data["sections"] }

    public init(
      carousel: Carousel? = nil,
      sections: [Section]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsLoyaltyPage.typename,
        "carousel": carousel._fieldData,
        "sections": sections._fieldData,
      ])
    }

    /// Carousel
    ///
    /// Parent Type: `CNCmsLoyaltyPage_Carousel`
    public struct Carousel: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsLoyaltyPage_Carousel }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("items", [Item]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        LoyaltyPageFragment.Carousel.self
      ] }

      public var items: [Item]? { __data["items"] }

      public init(
        items: [Item]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsLoyaltyPage_Carousel.typename,
          "items": items._fieldData,
        ])
      }

      /// Carousel.Item
      ///
      /// Parent Type: `CNCmsLoyaltyPage_Carousel_Items`
      public struct Item: DiscoverUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsLoyaltyPage_Carousel_Items }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsCNCmsHeroBannerBlock.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          LoyaltyPageFragment.Carousel.Item.self
        ] }

        public var asCNCmsHeroBannerBlock: AsCNCmsHeroBannerBlock? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// Carousel.Item.AsCNCmsHeroBannerBlock
        ///
        /// Parent Type: `CNCmsHeroBannerBlock`
        public struct AsCNCmsHeroBannerBlock: DiscoverUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = LoyaltyPageFragment.Carousel.Item
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(HeroBannerBlockFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            LoyaltyPageFragment.Carousel.Item.self,
            LoyaltyPageFragment.Carousel.Item.AsCNCmsHeroBannerBlock.self,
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

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var heroBannerBlockFragment: HeroBannerBlockFragment { _toFragment() }
          }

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

          public typealias Tag = HeroBannerBlockFragment.Tag

          public typealias Image = HeroBannerBlockFragment.Image

          public typealias Cta = HeroBannerBlockFragment.Cta

          public typealias Tracking = HeroBannerBlockFragment.Tracking
        }
      }
    }

    /// Section
    ///
    /// Parent Type: `CNCmsLoyaltyPage_Sections`
    public struct Section: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsLoyaltyPage_Sections }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsPageNavigationBarBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        LoyaltyPageFragment.Section.self
      ] }

      public var asCNCmsPageNavigationBarBlock: AsCNCmsPageNavigationBarBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Section.AsCNCmsPageNavigationBarBlock
      ///
      /// Parent Type: `CNCmsPageNavigationBarBlock`
      public struct AsCNCmsPageNavigationBarBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = LoyaltyPageFragment.Section
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsPageNavigationBarBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(PageNavigationBarBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          LoyaltyPageFragment.Section.self,
          LoyaltyPageFragment.Section.AsCNCmsPageNavigationBarBlock.self,
          PageNavigationBarBlockFragment.self
        ] }

        public var items: [Item]? { __data["items"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var pageNavigationBarBlockFragment: PageNavigationBarBlockFragment { _toFragment() }
        }

        public init(
          items: [Item]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsPageNavigationBarBlock.typename,
            "items": items._fieldData,
          ])
        }

        public typealias Item = PageNavigationBarBlockFragment.Item
      }
    }
  }

}