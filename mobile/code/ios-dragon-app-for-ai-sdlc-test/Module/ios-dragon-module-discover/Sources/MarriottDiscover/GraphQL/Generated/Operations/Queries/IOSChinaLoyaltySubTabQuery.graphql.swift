// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension DiscoverUXLGraph {
  struct IOSChinaLoyaltySubTabQuery: GraphQLQuery {
    public static let operationName: String = "IOSChinaLoyaltySubTabQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query IOSChinaLoyaltySubTabQuery($slug: String!, $audience: JSON, $previewSecret: String) { cncms { __typename serverTime loyaltyPage(slug: $slug, audience: $audience, previewSecret: $previewSecret) { __typename ...LoyaltyPageFragment } moreChoicesPage(slug: $slug, previewSecret: $previewSecret) { __typename ...MoreChoicesPageFragment } } }"#,
        fragments: [AuctionQualifierTagBlockFragment.self, CampaignPageNavigationItemBlockFragment.self, CircularCardBlockFragment.self, CobrandCardBlockCtaFragment.self, CobrandCardBlockFragment.self, HeroBannerBlockCtaFragment.self, HeroBannerBlockFragment.self, HotelCardBlockFragment.self, HotelCardBlockHotelCodesFragment.self, LoyaltyPageFragment.self, MarketingPageBottomSheetFragment.self, MarketingPageBottomSheetItemsCtaFragment.self, MarketingPageBottomSheetItemsFragment.self, MarketingPageBottomSheetTermsAndConditionFragment.self, MarketingPageFragment.self, MarketingPageNavigationItemBlockFragment.self, MarketingSectionBlockFragment.self, MarketingSectionBlockSubSectionsCtaFragment.self, MarketingSectionBlockSubSectionsFragment.self, MediaFragment.self, MerchandiseTrackingBlockFragment.self, MiniCardBlockFragment.self, MiniCardBlockTargetFragment.self, MoreChoicesPageFragment.self, OptionCardBlockFragment.self, PageNavigationBarBlockFragment.self, PageTrackingBlockFragment.self, PointsPerNightTagBlockFragment.self, PromotionCardBlockCtasFragment.self, PromotionCardBlockFragment.self, RegularTagBlockFragment.self, VerticalCardBlockFragment.self]
      ))

    public var slug: String
    public var audience: GraphQLNullable<JSON>
    public var previewSecret: GraphQLNullable<String>

    public init(
      slug: String,
      audience: GraphQLNullable<JSON>,
      previewSecret: GraphQLNullable<String>
    ) {
      self.slug = slug
      self.audience = audience
      self.previewSecret = previewSecret
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "slug": slug,
      "audience": audience,
      "previewSecret": previewSecret
    ] }

    public struct Data: DiscoverUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("cncms", Cncms.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLoyaltySubTabQuery.Data.self
      ] }

      public var cncms: Cncms { __data["cncms"] }

      public init(
        cncms: Cncms
      ) {
        self.init(unsafelyWithData: [
          "__typename": DiscoverUXLGraph.Objects.Query.typename,
          "cncms": cncms._fieldData,
        ])
      }

      /// Cncms
      ///
      /// Parent Type: `CNCmsQuery`
      public struct Cncms: DiscoverUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("serverTime", DiscoverUXLGraph.DateTime.self),
          .field("loyaltyPage", LoyaltyPage?.self, arguments: [
            "slug": .variable("slug"),
            "audience": .variable("audience"),
            "previewSecret": .variable("previewSecret")
          ]),
          .field("moreChoicesPage", MoreChoicesPage?.self, arguments: [
            "slug": .variable("slug"),
            "previewSecret": .variable("previewSecret")
          ]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLoyaltySubTabQuery.Data.Cncms.self
        ] }

        public var serverTime: DiscoverUXLGraph.DateTime { __data["serverTime"] }
        public var loyaltyPage: LoyaltyPage? { __data["loyaltyPage"] }
        public var moreChoicesPage: MoreChoicesPage? { __data["moreChoicesPage"] }

        public init(
          serverTime: DiscoverUXLGraph.DateTime,
          loyaltyPage: LoyaltyPage? = nil,
          moreChoicesPage: MoreChoicesPage? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": DiscoverUXLGraph.Objects.CNCmsQuery.typename,
            "serverTime": serverTime,
            "loyaltyPage": loyaltyPage._fieldData,
            "moreChoicesPage": moreChoicesPage._fieldData,
          ])
        }

        /// Cncms.LoyaltyPage
        ///
        /// Parent Type: `CNCmsLoyaltyPage`
        public struct LoyaltyPage: DiscoverUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsLoyaltyPage }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(LoyaltyPageFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLoyaltySubTabQuery.Data.Cncms.LoyaltyPage.self,
            LoyaltyPageFragment.self
          ] }

          public var carousel: Carousel? { __data["carousel"] }
          public var sections: [Section]? { __data["sections"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var loyaltyPageFragment: LoyaltyPageFragment { _toFragment() }
          }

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

          public typealias Carousel = LoyaltyPageFragment.Carousel

          public typealias Section = LoyaltyPageFragment.Section
        }

        /// Cncms.MoreChoicesPage
        ///
        /// Parent Type: `CNCmsMoreChoicesPage`
        public struct MoreChoicesPage: DiscoverUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { DiscoverUXLGraph.Objects.CNCmsMoreChoicesPage }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(MoreChoicesPageFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLoyaltySubTabQuery.Data.Cncms.MoreChoicesPage.self,
            MoreChoicesPageFragment.self
          ] }

          public var title: String? { __data["title"] }
          public var sections: [Section]? { __data["sections"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var moreChoicesPageFragment: MoreChoicesPageFragment { _toFragment() }
          }

          public init(
            title: String? = nil,
            sections: [Section]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": DiscoverUXLGraph.Objects.CNCmsMoreChoicesPage.typename,
              "title": title,
              "sections": sections._fieldData,
            ])
          }

          public typealias Section = MoreChoicesPageFragment.Section
        }
      }
    }
  }

}