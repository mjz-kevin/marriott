//
//  LoyaltySubPageModel+DataMapping.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/5/12.
//

import Foundation
import Common

extension DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery.Data.Cncms {
    
    var asLoyaltySubPageModel: LoyaltySubPageModel {
        .init(loyaltyPage: loyaltyPage?.asLoyaltyPageModel,
              moreChoicesPage: moreChoicesPage?.asMoreChoicesModel,
              serverTime: DateFormatter.date(string: serverTime))
    }
}

private extension DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery.Data.Cncms.LoyaltyPage {
    
    var asLoyaltyPageModel: LoyaltySubPageModel.LoyaltyPage {
        .init(carousel: .init(items: carousel?.items?.compactMap { $0.asCNCmsHeroBannerBlock?.asItemModel }),
              pages: sections?.compactMap(\.asCNCmsPageNavigationBarBlock?.items).flatMap(\.self).compactMap(\.asLoyaltyPageModel))
    }
}

private extension DiscoverUXLGraph.LoyaltyPageFragment.Section.AsCNCmsPageNavigationBarBlock.Item {
    
    var asLoyaltyPageModel: LoyaltySubPageModel.LoyaltyPage.Page? {
        if let campaigin = asCNCmsCampaignPageNavigationItemBlock?.asCampaignModel {
            return .campaign(campaigin)
        }
        if let marketing = asCNCmsMarketingPageNavigationItemBlock?.asMarketingModel {
            return .marketing(marketing)
        }
        return nil
    }
}

private extension DiscoverUXLGraph.PageNavigationBarBlockFragment.Item.AsCNCmsMarketingPageNavigationItemBlock {
    
    var asMarketingModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage {
        .init(targetId: targetId,
              title: name,
              sections: page?.sections?.compactMap(\.asCNCmsMarketingSectionBlock?.asSectionModel),
              bottomSheet: .init(title: page?.bottomSheet?.title,
                                 items: page?.bottomSheet?.items?.map(\.asItemModel),
                                 termsAndCondition: page?.bottomSheet?.termsAndCondition.map { .init(title: $0.title, target: $0.target?.toUrl()) },
                                 tracking: page?.bottomSheet?.trackings?.first?.asTrackingModel),
              pageName: trackings?.first?.asCNCmsPageTrackingBlock?.pageName)
    }
}

private extension DiscoverUXLGraph.MarketingPageFragment.Section.AsCNCmsMarketingSectionBlock {
    
    var asSectionModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section {
        .init(icon: .init(url: icon?.url?.toUrl()),
              title: title,
              description: description,
              subSections: subSections?.map(\.asSubSectionModel),
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockFragment.SubSection {
    
    var asSubSectionModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(title: title,
              cta: .init(text: cta?.text, target: cta?.target?.toUrl()),
              card: cardList?.asCardModel,
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension Array where Element == DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList {
    
    var asCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card? {
        let promotionCards = compactMap(\.asCNCmsPromotionCardBlock)
        if !promotionCards.isEmpty {
            return .promotionCard(promotionCards.map(\.asPromotionCardModel))
        }
        
        if let hotelCards = compactMap(\.asCNCmsHotelCardBlock).first?.asHotelCardModel {
            return .hotelCard(hotelCards)
        }
        
        let miniCards = compactMap(\.asCNCmsMiniCardBlock)
        if !miniCards.isEmpty {
            return .miniCard(miniCards.map(\.asMiniCardModel))
        }
        
        let verticalCards = compactMap(\.asCNCmsVerticalCardBlock)
        if !verticalCards.isEmpty {
            return .verticalCard(verticalCards.map(\.asVerticalCardModel))
        }
        
        let circularCards = compactMap(\.asCNCmsCircularCardBlock)
        if !circularCards.isEmpty {
            return .circularCard(circularCards.map(\.asCircularCardModel))
        }
        
        if let cobrandCard = compactMap(\.asCNCmsCobrandCardBlock).first?.asCobrandCardModel {
            return .cobrandCard(cobrandCard)
        }
        
        return nil
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCobrandCardBlock {
    
    var asCobrandCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.CobrandCard {
        .init(title: title,
              body: body,
              image: .init(url: image?.url?.toUrl()),
              cta: cta.map { .init(text: $0.text, target: $0.target?.toUrl()) },
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCircularCardBlock {
    
    var asCircularCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.CircularCard {
        let asset: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.CircularCard.Asset? = if let image {
            .image(image.url?.toUrl())
        } else if let icon {
            .icon(icon.url?.toUrl())
        } else {
            nil
        }
        return .init(asset: asset,
                     overline: overline,
                     title: title,
                     target: target?.toUrl(),
                     tracking: trackings?.first?.asTrackingModel)
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsVerticalCardBlock {
    
    var asVerticalCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.VerticalCard {
        .init(tag: tags?.first?.asCNCmsRegularTagBlock.map { .init(icon: $0.icon?.asIconModel, text: $0.text) },
              image: .init(url: image?.url?.toUrl()),
              overline: overline,
              title: title,
              target: target?.toUrl(),
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension  DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsMiniCardBlock {
    
    var asMiniCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard {
        .init(style: style?.asStyleModel,
              icon: .init(url: icon?.url?.toUrl()),
              title: title,
              body: body,
              miniCardTarget: miniCardTarget?.asTargetModel,
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension GraphQLEnum<DiscoverUXLGraph.CNCmsMiniCardBlock_style> {
    
    var asStyleModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard.Style? {
        switch value {
        case .white: .white
        case .coral: .coral
        case .green: .green
        case .blue: .blue
        case .yellow: .yellow
        case .none: nil
        }
    }
}

private extension  DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsMiniCardBlock.MiniCardTarget {
    
    var asTargetModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard.Target? {
        guard let type = type?.value else { return nil }
        switch type {
        case .openDeeplink:
            return .openDeeplink(value?.toUrl())
        case .openBottomSheet:
            return .openBottomSheet(value)
        }
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsHotelCardBlock {
    
    var asHotelCardModel: [LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.HotelCard]? {
        hotelCodes?
            .map {
                LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.HotelCard(code: $0.code, tracking: $0.trackings?.first?.asTrackingModel)
            }
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsPromotionCardBlock {
    
    var asPromotionCardModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.PromotionCard {
        .init(tag: tags?.first?.asTagModel,
              overline: overline,
              title: title,
              body: body,
              image: .init(url: image?.url?.toUrl()),
              target: target?.toUrl(),
              ctas: ctas?.map { .init(text: $0.text, target: $0.target?.toUrl()) },
              loyaltyStripInd: loyaltyStripInd,
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsPromotionCardBlock.Tag {
    
    var asTagModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.PromotionCard.Tag? {
        if let tag = asCNCmsRegularTagBlock {
            return .regular(.init(icon: tag.icon?.asIconModel, text: tag.text))
        }
        if let tag = asCNCmsPointsPerNightTagBlock, let pointsPerNight = tag.pointsPerNight {
            return .pointsPerNight(pointsPerNight)
        }
        if let tag = asCNCmsAuctionQualifierTagBlock, let entryPoints = tag.entryPoints {
            return .auctionQualifier(entryPoints)
        }
        return nil
    }
}

private extension DiscoverUXLGraph.MarketingPageBottomSheetFragment.Item {
    
    var asItemModel: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.BottomSheet.Item {
        .init(icon: icon?.asIconModel,
              title: title,
              redeemIdentifier: redeemIdentifier,
              body: body?.asBottomSheetBody.map { .init(overline: $0.overline, title: $0.title, body: $0.body) },
              cta: cta?.asCtaModel)
    }
}

private extension DiscoverUXLGraph.MarketingPageBottomSheetItemsFragment.Icon {
    
    var asIconModel: LoyaltySubPageModel.Icon {
        .init(url: url?.toUrl())
    }
}

private extension DiscoverUXLGraph.MarketingPageBottomSheetItemsFragment.Cta {
    
    var asCtaModel: LoyaltySubPageModel.Cta {
        .init(text: text, target: target?.toUrl())
    }
}

private extension DiscoverUXLGraph.PageNavigationBarBlockFragment.Item.AsCNCmsCampaignPageNavigationItemBlock {
    
    var asCampaignModel: LoyaltySubPageModel.LoyaltyPage.Page.CampaignPage {
        .init(targetId: targetId, title: name, url: url?.toUrl(), pageName: trackings?.first?.asCNCmsPageTrackingBlock?.pageName)
    }
}

private extension DiscoverUXLGraph.LoyaltyPageFragment.Carousel.Item.AsCNCmsHeroBannerBlock {
    
    var asItemModel: LoyaltySubPageModel.LoyaltyPage.Carousel.Item {
        .init(tag: tags?.first?.asCNCmsRegularTagBlock.map { .init(icon: $0.icon?.asIconModel, text: $0.text) },
              title: title,
              body: body,
              image: .init(url: image?.url?.toUrl()),
              cta: .init(text: cta?.text, target: cta?.target?.toUrl()),
              target: target?.toUrl(),
              endDateTime: endDateTime.flatMap { DateFormatter.date(string: $0) },
              tracking: trackings?.first?.asTrackingModel)
    }
}

private extension DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery.Data.Cncms.MoreChoicesPage {
    
    var asMoreChoicesModel: LoyaltySubPageModel.MoreChoicesPage {
        .init(title: title, sections: sections?.map(\.asCNCmsOptionCardBlock).map {
            LoyaltySubPageModel.MoreChoicesPage.Section(title: $0?.title,
                                                        icon: .init(url: $0?.icon?.url?.toUrl()),
                                                        target: $0?.target?.toUrl(),
                                                        tracking: $0?.trackings?.first?.asTrackingModel)
        })
    }
}

private extension DiscoverUXLGraph.RegularTagBlockFragment.Icon {
    
    var asIconModel: LoyaltySubPageModel.Icon {
        .init(url: url?.toUrl())
    }
}

private protocol MerchandiseTrackingMapper {
    
    var lane: String? { get }
    var type: String? { get }
    var msg: String? { get }
}

private protocol TrackingMapper {
    
    var merchandiseTrackingMapper: MerchandiseTrackingMapper? { get }
    var asTrackingModel: LoyaltySubPageModel.Tracking { get }
}

private extension TrackingMapper {
    
    var asTrackingModel: LoyaltySubPageModel.Tracking {
        .init(lane: merchandiseTrackingMapper?.lane, type: merchandiseTrackingMapper?.type, msg: merchandiseTrackingMapper?.msg)
    }
}

extension DiscoverUXLGraph.OptionCardBlockFragment.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsPromotionCardBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsMiniCardBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsVerticalCardBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCircularCardBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCobrandCardBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsHotelCardBlock.HotelCode.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingPageFragment.BottomSheet.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingPageFragment.Section.AsCNCmsMarketingSectionBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.MarketingSectionBlockFragment.SubSection.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}
extension DiscoverUXLGraph.LoyaltyPageFragment.Carousel.Item.AsCNCmsHeroBannerBlock.Tracking.AsCNCmsMerchandiseTrackingBlock: MerchandiseTrackingMapper {}

extension DiscoverUXLGraph.OptionCardBlockFragment.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsPromotionCardBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsMiniCardBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsVerticalCardBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCircularCardBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsCobrandCardBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockSubSectionsFragment.CardList.AsCNCmsHotelCardBlock.HotelCode.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingPageFragment.BottomSheet.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingPageFragment.Section.AsCNCmsMarketingSectionBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.MarketingSectionBlockFragment.SubSection.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
extension DiscoverUXLGraph.LoyaltyPageFragment.Carousel.Item.AsCNCmsHeroBannerBlock.Tracking: TrackingMapper {
    fileprivate var merchandiseTrackingMapper: (any MerchandiseTrackingMapper)? { asCNCmsMerchandiseTrackingBlock }
}
