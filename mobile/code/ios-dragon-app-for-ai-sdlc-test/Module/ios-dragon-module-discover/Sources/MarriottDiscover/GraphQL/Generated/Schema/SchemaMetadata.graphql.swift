// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public protocol DiscoverUXLGraph_SelectionSet: ApolloAPI.SelectionSet & ApolloAPI.RootSelectionSet
where Schema == DiscoverUXLGraph.SchemaMetadata {}

public protocol DiscoverUXLGraph_InlineFragment: ApolloAPI.SelectionSet & ApolloAPI.InlineFragment
where Schema == DiscoverUXLGraph.SchemaMetadata {}

public protocol DiscoverUXLGraph_MutableSelectionSet: ApolloAPI.MutableRootSelectionSet
where Schema == DiscoverUXLGraph.SchemaMetadata {}

public protocol DiscoverUXLGraph_MutableInlineFragment: ApolloAPI.MutableSelectionSet & ApolloAPI.InlineFragment
where Schema == DiscoverUXLGraph.SchemaMetadata {}

public extension DiscoverUXLGraph {
  typealias SelectionSet = DiscoverUXLGraph_SelectionSet

  typealias InlineFragment = DiscoverUXLGraph_InlineFragment

  typealias MutableSelectionSet = DiscoverUXLGraph_MutableSelectionSet

  typealias MutableInlineFragment = DiscoverUXLGraph_MutableInlineFragment

  enum SchemaMetadata: ApolloAPI.SchemaMetadata {
    public static let configuration: any ApolloAPI.SchemaConfiguration.Type = SchemaConfiguration.self

    @_spi(Execution) public static func objectType(forTypename typename: String) -> ApolloAPI.Object? {
      switch typename {
      case "CNCmsAuctionQualifierTagBlock": return DiscoverUXLGraph.Objects.CNCmsAuctionQualifierTagBlock
      case "CNCmsCampaignCardBlock": return DiscoverUXLGraph.Objects.CNCmsCampaignCardBlock
      case "CNCmsCampaignPageNavigationItemBlock": return DiscoverUXLGraph.Objects.CNCmsCampaignPageNavigationItemBlock
      case "CNCmsCircularCardBlock": return DiscoverUXLGraph.Objects.CNCmsCircularCardBlock
      case "CNCmsCobrandCardBlock": return DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock
      case "CNCmsCobrandCardBlock_Cta": return DiscoverUXLGraph.Objects.CNCmsCobrandCardBlock_Cta
      case "CNCmsHeroBannerBlock": return DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock
      case "CNCmsHeroBannerBlock_Cta": return DiscoverUXLGraph.Objects.CNCmsHeroBannerBlock_Cta
      case "CNCmsHotelCardBlock": return DiscoverUXLGraph.Objects.CNCmsHotelCardBlock
      case "CNCmsHotelCardBlock_HotelCodes": return DiscoverUXLGraph.Objects.CNCmsHotelCardBlock_HotelCodes
      case "CNCmsLoyaltyPage": return DiscoverUXLGraph.Objects.CNCmsLoyaltyPage
      case "CNCmsLoyaltyPage_Carousel": return DiscoverUXLGraph.Objects.CNCmsLoyaltyPage_Carousel
      case "CNCmsMarketingPage": return DiscoverUXLGraph.Objects.CNCmsMarketingPage
      case "CNCmsMarketingPageNavigationItemBlock": return DiscoverUXLGraph.Objects.CNCmsMarketingPageNavigationItemBlock
      case "CNCmsMarketingPage_BottomSheet": return DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet
      case "CNCmsMarketingPage_BottomSheet_Items": return DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items
      case "CNCmsMarketingPage_BottomSheet_Items_Cta": return DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_Items_Cta
      case "CNCmsMarketingPage_BottomSheet_TermsAndCondition": return DiscoverUXLGraph.Objects.CNCmsMarketingPage_BottomSheet_TermsAndCondition
      case "CNCmsMarketingSectionBlock": return DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock
      case "CNCmsMarketingSectionBlock_SubSections": return DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections
      case "CNCmsMarketingSectionBlock_SubSections_Cta": return DiscoverUXLGraph.Objects.CNCmsMarketingSectionBlock_SubSections_Cta
      case "CNCmsMedia": return DiscoverUXLGraph.Objects.CNCmsMedia
      case "CNCmsMerchandiseTrackingBlock": return DiscoverUXLGraph.Objects.CNCmsMerchandiseTrackingBlock
      case "CNCmsMiniCardBlock": return DiscoverUXLGraph.Objects.CNCmsMiniCardBlock
      case "CNCmsMiniCardBlock_Target": return DiscoverUXLGraph.Objects.CNCmsMiniCardBlock_Target
      case "CNCmsMoreChoicesPage": return DiscoverUXLGraph.Objects.CNCmsMoreChoicesPage
      case "CNCmsOptionCardBlock": return DiscoverUXLGraph.Objects.CNCmsOptionCardBlock
      case "CNCmsPageNavigationBarBlock": return DiscoverUXLGraph.Objects.CNCmsPageNavigationBarBlock
      case "CNCmsPageTrackingBlock": return DiscoverUXLGraph.Objects.CNCmsPageTrackingBlock
      case "CNCmsPointsPerNightTagBlock": return DiscoverUXLGraph.Objects.CNCmsPointsPerNightTagBlock
      case "CNCmsPromotionCardBlock": return DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock
      case "CNCmsPromotionCardBlock_Ctas": return DiscoverUXLGraph.Objects.CNCmsPromotionCardBlock_Ctas
      case "CNCmsQuery": return DiscoverUXLGraph.Objects.CNCmsQuery
      case "CNCmsRegularTagBlock": return DiscoverUXLGraph.Objects.CNCmsRegularTagBlock
      case "CNCmsVerticalCardBlock": return DiscoverUXLGraph.Objects.CNCmsVerticalCardBlock
      case "Query": return DiscoverUXLGraph.Objects.Query
      default: return nil
      }
    }
  }

  enum Objects {}
  enum Interfaces {}
  enum Unions {}

}
