//
//  LoyaltyViewModel.swift
//  MarriottDiscover
//
//  Created by layne on 2026/5/14.
//  
//

import Foundation
import Common
import UXL

@MainActor
@Observable
class LoyaltyViewModel: ObservableObject {
    private let service: CMSService
    var isLoading: Bool = true
    var model: LoyaltySubPageModel = LoyaltySubPageModel.fallBack
    
    var contentContainerModel: ContentContainerModel = .init(contents: [])
    var heroModels: [HeroModel] = []
    
    init(service: CMSService) {
        self.service = service
    }
    
    func fetch(_ enabled: Bool, _ loyaltyInfo: SharedLoyaltyInfo?) async {
        if enabled {
            let jsonValue = [String: String]().also {
                $0["memberCountry"] = loyaltyInfo?.contactInfo?.address.countryCode
                $0["memberLevel"] = loyaltyInfo?.tierLevel.memberLevel
                $0["memberPointsBalance"] = loyaltyInfo.map { "\($0.currentPointsBalance)" }
                $0["memberNightsNextLevel"] = loyaltyInfo?.nightsToNextTier.map { "\($0)" }
                $0["memberDaysSinceJoining"] = loyaltyInfo?.daysSinceJoining
            }
            let audience = try? DiscoverUXLGraph.JSON(_jsonValue: jsonValue)
    
#if DEBUG
            let slug = UserDefaults.standard.string(forKey: "com.marriott.localCMSSlug") ?? "master"
#else
            let slug = "master"
#endif
            let query = DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery(slug: slug,
                                                                    audience: audience.map { .some($0) } ?? .none,
                                                                    previewSecret: previewSecret)
            let result = await service.fetch(query: query)
            if let result {
                model = result
            } else {
                model = LoyaltySubPageModel.fallBack
            }
        } else {
            model = LoyaltySubPageModel.fallBack
        }
        
        buildHeroModels()
        buildContentContainerModel()
        
        isLoading = false
    }
    
    private func buildContentContainerModel() {
        var contents: [any DiscoverContent] = []
        if let pages = model.loyaltyPage?.pages {
            contents = pages.compactMap { page in
                switch page {
                case .campaign(let web):
                    guard let url = web.url else { return nil }
                    return WebContent(title: web.title ?? "", url: url, contentId: web.targetId, pageName: web.pageName)
                case .marketing(let native):
                    return NativeContent(
                        title: native.title ?? "",
                        contentId: native.targetId,
                        pageName: native.pageName,
                        sections: native.sections?.compactMap { $0.toViewSection } ?? [],
                        moreOptions: model.moreChoicesPage?.toMoreOptionsModel,
                        bottomSheet: native.bottomSheet?.toViewBottomSheet
                    )
                }
            }
        }
        
        contentContainerModel = ContentContainerModel(contents: contents)
    }
    
    private func buildHeroModels() {
        guard let items = model.loyaltyPage?.carousel?.items else {
            heroModels = []
            return
        }
        
        heroModels = items.map {
            $0.toHeroModel(serverTime: model.serverTime)
        }
    }
}

extension LoyaltyViewModel {
    func currentTabContent(_ index: Int) -> DiscoverContent? {
        contentContainerModel.contents[safe: index]
    }
    
    var tabTitles: [String] {
        contentContainerModel.contents.map(\.title)
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section {
    var toViewSection: NativeContent.Section? {
        NativeContent.Section.init(
            icon: icon?.url,
            title: title ?? "",
            subtitle: description,
            components: subSections?.compactMap{ $0.toComponent } ?? [],
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.BottomSheet {
    var toViewBottomSheet: BottomSheet.Model? {
        .init(
            title: self.title ?? "",
            items: items?.enumerated().compactMap{ $0.element.toViewItem(index: $0.offset) } ?? [],
            termsAndCondition: BottomSheet.TermsAndCondition.init(title: termsAndCondition?.title, url: termsAndCondition?.target),
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.BottomSheet.Item {
    func toViewItem(index: Int) -> BottomSheet.Item? {
        .init(
            id: redeemIdentifier ?? "\(index)",
            title: title ?? "",
            icon: icon?.url,
            content: BottomSheet.Item.Content.init(overline: body?.overline, title: body?.title, content: body?.body?.compactMap{ $0 } ?? []),
            cta: BottomSheet.Item.CTA.init(title: cta?.text, url: cta?.target)
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
    var toComponent: NativeContentComponent {
        let headerTitle = title?.nilIfBlank()
        let headerCta = cta?.text?.nilIfBlank()
        
        let header: ComponentHeader? =
        if headerTitle != nil || headerCta != nil {
            .init(title: headerTitle, cta: headerCta, ctaUrl: cta?.target, tracking: tracking)
        } else {
            nil
        }
        
        return switch self.card {
        case .promotionCard(let cards)?:
            LargeCardSection(
                header: header,
                models: cards.map { $0.toLargeCard },
                tracking: tracking
            )
        case .verticalCard(let cards)?:
            VerticalCardSection(
                header: header,
                models: cards.map { $0.toVerticalCard },
                tracking: tracking
            )
        case .miniCard(let cards)?:
            ThemedCardSection(
                header: header,
                models: cards.map { $0.toThemedCard },
                tracking: tracking
            )
        case .hotelCard(let cards)?:
            HorizontalCardSection(
                header: header,
                models: cards.compactMap { $0.toHorizontalCard },
                tracking: tracking
            )
        case .circularCard(let cards)?:
            QuickActionCardSection(
                header: header,
                models: cards.map { $0.toQuickActionCard },
                tracking: tracking
            )
        case .cobrandCard(let card)?:
            CobrandCard(
                header: header,
                title: card.title ?? "",
                subTitle: card.body ?? "",
                image: card.image?.url,
                callToAction: .init(title: card.cta?.text, destination: card.cta?.target),
                tracking: tracking
            )
        case nil:
            QuickActionCardSection(
                header: header,
                models: [],
                tracking: tracking
            )
        }
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.PromotionCard {
    var toLargeCard: LargeCard {
        let buttonsPair: LargeCard.ButtonsPair?
        if let first = ctas?.first {
            var pair = LargeCard.ButtonsPair.init(primaryButton: .init(title: first.text ?? "", destination: first.target))
            if let second = ctas?[safe: 1] {
                pair.secondaryButton = .init(title: second.text ?? "", destination: second.target)
            }
            buttonsPair = pair
        } else {
            buttonsPair = nil
        }
        
        return .init(
            title: title ?? "",
            subTitle: body,
            overline: overline,
            image: image?.url,
            destination: target,
            tag: tag.map { $0.toViewTag },
            enableTierBanner: loyaltyStripInd ?? false,
            buttonsPair: buttonsPair,
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.VerticalCard {
    var toVerticalCard: VerticalCard {
        .init(
            title: overline ?? "",
            subTitle: title ?? "",
            image: image?.url,
            destination: target,
            tagIcon: tag?.icon?.url,
            tagTitle: tag?.text,
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard {
    var toThemedCard: ThemedCard {
        let action: ThemedCard.Action? =
        switch miniCardTarget {
        case .openDeeplink(let url)?:
                .openDeeplink(url)
        case .openBottomSheet(let redeemId)?:
                .openBottomSheet(redeemId: redeemId)
        case nil:
            nil
        }
        
        return .init(
            style: style?.toViewStyle ?? .white,
            title: title ?? "",
            subTitle: body ?? "",
            iconURL: icon?.url,
            action: action,
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.HotelCard {
    var toHorizontalCard: HorizontalCard? {
        if let code {
            .init(code: code, tracking: tracking)
        } else {
            nil
        }
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.CircularCard {
    var toQuickActionCard: QuickActionCard {
        let cardAsset: QuickActionCard.Asset? =
        switch asset {
        case .icon(let url)?: .icon(url)
        case .image(let url)?: .image(url)
        default: nil
        }
        
        return .init(
            title: overline ?? "",
            subTitle: title,
            destination: target,
            asset: cardAsset,
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.PromotionCard.Tag {
    var toViewTag: LargeCard.Tag {
        switch self {
        case .regular(let tag):
                .init(content: .regular(title: tag.text ?? "", iconURL: tag.icon?.url))
        case .pointsPerNight(let points):
                .init(content: .redemption(pointsPerNight: Int(points)))
        case .auctionQualifier(let points):
                .init(content: .auction(entryPoints: Int(points)))
        }
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard.Style {
    var toViewStyle: ThemedCard.Style {
        switch self {
        case .white: .white
        case .coral: .coral
        case .green: .green
        case .blue: .blue
        case .yellow: .yellow
        }
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Carousel.Item {
    func toHeroModel(serverTime: Date?) -> HeroModel {
        .init(
            tagTitle: tag?.text,
            tagIcon: tag?.icon?.url,
            image: image?.url,
            title: title,
            subtitle: body,
            cta: cta?.text,
            ctaUrl: cta?.target,
            destination: target,
            countdown: .init(serverTime: serverTime, endTime: endDateTime),
            tracking: tracking
        )
    }
}

extension LoyaltySubPageModel.MoreChoicesPage {
    var toMoreOptionsModel: MoreOptionsModel? {
        guard let sections, !sections.isEmpty else { return nil }
        return MoreOptionsModel(
            title: title ?? "",
            items: sections.map { .init(title: $0.title ?? "", image: $0.icon?.url, destination: $0.target, tracking: $0.tracking) }
        )
    }
}
