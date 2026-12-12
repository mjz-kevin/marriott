// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct MarketingPageFragment: DiscoverUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment MarketingPageFragment on CNCmsMarketingPage { __typename sections { __typename ...MarketingSectionBlockFragment } bottomSheet { __typename ...MarketingPageBottomSheetFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("sections", [Section]?.self),
      .field("bottomSheet", BottomSheet?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      MarketingPageFragment.self
    ] }

    public var sections: [Section]? { __data["sections"] }
    public var bottomSheet: BottomSheet? { __data["bottomSheet"] }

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

    /// Section
    ///
    /// Parent Type: `CNCmsMarketingPage_Sections`
    public struct Section: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Unions.CNCmsMarketingPage_Sections }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsCNCmsMarketingSectionBlock.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageFragment.Section.self
      ] }

      public var asCNCmsMarketingSectionBlock: AsCNCmsMarketingSectionBlock? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Section.AsCNCmsMarketingSectionBlock
      ///
      /// Parent Type: `CNCmsMarketingSectionBlock`
      public struct AsCNCmsMarketingSectionBlock: DiscoverUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = MarketingPageFragment.Section
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(MarketingSectionBlockFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          MarketingPageFragment.Section.self,
          MarketingPageFragment.Section.AsCNCmsMarketingSectionBlock.self,
          MarketingSectionBlockFragment.self
        ] }

        public var icon: Icon? { __data["icon"] }
        public var title: String? { __data["title"] }
        public var description: String? { __data["description"] }
        public var subSections: [SubSection]? { __data["subSections"] }
        public var trackings: [Tracking]? { __data["trackings"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var marketingSectionBlockFragment: MarketingSectionBlockFragment { _toFragment() }
        }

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

        public typealias Icon = MarketingSectionBlockFragment.Icon

        public typealias SubSection = MarketingSectionBlockFragment.SubSection

        public typealias Tracking = MarketingSectionBlockFragment.Tracking
      }
    }

    /// BottomSheet
    ///
    /// Parent Type: `CNCmsMarketingPage_BottomSheet`
    public struct BottomSheet: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(MarketingPageBottomSheetFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        MarketingPageFragment.BottomSheet.self,
        MarketingPageBottomSheetFragment.self
      ] }

      public var title: String? { __data["title"] }
      public var items: [Item]? { __data["items"] }
      public var termsAndCondition: TermsAndCondition? { __data["termsAndCondition"] }
      public var trackings: [Tracking]? { __data["trackings"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var marketingPageBottomSheetFragment: MarketingPageBottomSheetFragment { _toFragment() }
      }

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

      public typealias Item = MarketingPageBottomSheetFragment.Item

      public typealias TermsAndCondition = MarketingPageBottomSheetFragment.TermsAndCondition

      public typealias Tracking = MarketingPageBottomSheetFragment.Tracking
    }
  }

}