// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingPageBottomSheetItemsFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingPageBottomSheetItemsFragment on CNCmsMarketingPage_BottomSheet_Items { __typename icon { __typename ...MediaFragment } title redeemIdentifier body cta { __typename ...MarketingPageBottomSheetItemsCtaFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("icon", Icon?.self),
      .field("title", String?.self),
      .field("redeemIdentifier", String?.self),
      .field("body", DiscoverUXLGraph.JSON?.self),
      .field("cta", Cta?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingPageBottomSheetItemsFragment.self
    ] }

    public var icon: Icon? { __data["icon"] }
    public var title: String? { __data["title"] }
    public var redeemIdentifier: String? { __data["redeemIdentifier"] }
    public var body: DiscoverUXLGraph.JSON? { __data["body"] }
    public var cta: Cta? { __data["cta"] }

    public init(
      icon: Icon? = nil,
      title: String? = nil,
      redeemIdentifier: String? = nil,
      body: DiscoverUXLGraph.JSON? = nil,
      cta: Cta? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items.typename,
        "icon": icon._fieldData,
        "title": title,
        "redeemIdentifier": redeemIdentifier,
        "body": body,
        "cta": cta._fieldData,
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
        MarketingPageBottomSheetItemsFragment.Icon.self,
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
    /// Parent Type: `CNCmsMarketingPage_BottomSheet_Items_Cta`
    public struct Cta: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items_Cta }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingPageBottomSheetItemsCtaFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageBottomSheetItemsFragment.Cta.self,
        MarketingPageBottomSheetItemsCtaFragment.self
      ] }

      public var text: String? { __data["text"] }
      public var target: String? { __data["target"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingPageBottomSheetItemsCtaFragment: MarketingPageBottomSheetItemsCtaFragment { _toFragment() }
      }

      public init(
        text: String? = nil,
        target: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items_Cta.typename,
          "text": text,
          "target": target,
        ])
      }
    }
  }

}