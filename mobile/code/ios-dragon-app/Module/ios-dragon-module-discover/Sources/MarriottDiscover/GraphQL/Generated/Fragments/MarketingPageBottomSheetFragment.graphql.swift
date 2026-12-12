// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingPageBottomSheetFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingPageBottomSheetFragment on CNCmsMarketingPage_BottomSheet { __typename title items { __typename ...MarketingPageBottomSheetItemsFragment } termsAndCondition { __typename ...MarketingPageBottomSheetTermsAndConditionFragment } trackings { __typename ...MerchandiseTrackingBlockFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("title", String?.self),
      .field("items", [Item]?.self),
      .field("termsAndCondition", TermsAndCondition?.self),
      .field("trackings", [Tracking]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingPageBottomSheetFragment.self
    ] }

    public var title: String? { __data["title"] }
    public var items: [Item]? { __data["items"] }
    public var termsAndCondition: TermsAndCondition? { __data["termsAndCondition"] }
    public var trackings: [Tracking]? { __data["trackings"] }

    public init(
      title: String? = nil,
      items: [Item]? = nil,
      termsAndCondition: TermsAndCondition? = nil,
      trackings: [Tracking]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet.typename,
        "title": title,
        "items": items._fieldData,
        "termsAndCondition": termsAndCondition._fieldData,
        "trackings": trackings._fieldData,
      ])
    }

    /// Item
    ///
    /// Parent Type: `CNCmsMarketingPage_BottomSheet_Items`
    public struct Item: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingPageBottomSheetItemsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageBottomSheetFragment.Item.self,
        MarketingPageBottomSheetItemsFragment.self
      ] }

      public var icon: Icon? { __data["icon"] }
      public var title: String? { __data["title"] }
      public var redeemIdentifier: String? { __data["redeemIdentifier"] }
      public var body: DiscoverUXLGraph.JSON? { __data["body"] }
      public var cta: Cta? { __data["cta"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingPageBottomSheetItemsFragment: MarketingPageBottomSheetItemsFragment { _toFragment() }
      }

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

      public typealias Icon = MarketingPageBottomSheetItemsFragment.Icon

      public typealias Cta = MarketingPageBottomSheetItemsFragment.Cta
    }

    /// TermsAndCondition
    ///
    /// Parent Type: `CNCmsMarketingPage_BottomSheet_TermsAndCondition`
    public struct TermsAndCondition: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_TermsAndCondition }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingPageBottomSheetTermsAndConditionFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageBottomSheetFragment.TermsAndCondition.self,
        MarketingPageBottomSheetTermsAndConditionFragment.self
      ] }

      public var title: String? { __data["title"] }
      public var target: String? { __data["target"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingPageBottomSheetTermsAndConditionFragment: MarketingPageBottomSheetTermsAndConditionFragment { _toFragment() }
      }

      public init(
        title: String? = nil,
        target: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_TermsAndCondition.typename,
          "title": title,
          "target": target,
        ])
      }
    }

    /// Tracking
    ///
    /// Parent Type: `CNCmsMarketingPage_BottomSheet_Trackings`
    public struct Tracking: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingPage_BottomSheet_Trackings }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMerchandiseTrackingBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageBottomSheetFragment.Tracking.self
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

        public typealias RootEntityType = MarketingPageBottomSheetFragment.Tracking
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MerchandiseTrackingBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingPageBottomSheetFragment.Tracking.self,
          MarketingPageBottomSheetFragment.Tracking.AsCNCmsMerchandiseTrackingBlock.self,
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