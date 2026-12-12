//
//  LargeCardCarousel.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/24.
//

import SwiftUI
import CommonUI

struct LargeCardSection: NativeContentComponent {
    let type: NativeContent.ComponentType = .largeCard
    let header: ComponentHeader?
    var models: [LargeCard]
    let tracking: LoyaltySubPageModel.Tracking?
}

struct LargeCardCarousel: View {
    let section: LargeCardSection
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName
    
    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(Array(section.models.enumerated()), id: \.offset) { index, card in
                LargeCardView(model: card) {
                    trackMerchandisingClick(index: index, card: card)
                }
                .trackMerchandisingLoad(tracking: card.tracking, position: index + 1)
            }
        }
        .scrollClipDisabled()
        .contentMargins(.horizontal, .space.xLarge, for: .scrollContent)
        .padding(.horizontal, -.space.xLarge)
    }
    
    private func trackMerchandisingClick(index: Int, card: LargeCard) {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: card.tracking?.lane,
            tracking: .init(
                analyticsName: card.tracking?.msg,
                analyticsCategory: card.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

// MARK: - Preview

#Preview("Large Card Carousel", traits: .discover) {
    let models = [
        LargeCard(
            title: "预订 All-Inclusive by Marriott Bonvoy，或享更多方式购积分",
            subTitle: "探索令人心动的酒店和度假酒店，感受每次旅行的非凡体验",
            overline: "小标题",
            image: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"),
            tag: .init(content: .regular(title: "卡片标签")),
            buttonsPair: .init(
                primaryButton: .init(title: "立即预订", destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW")),
                secondaryButton: .init(title: "查看详情", destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"))
            ),
            tracking: nil
        ),
        LargeCard(
            title: "利用积分兑换免费房晚",
            subTitle: "兑换住宿每晚 5,000 起积分",
            overline: "小标签",
            image: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"),
            tag: .init(content: .redemption(pointsPerNight: 5000)),
            enableTierBanner: true,
            buttonsPair: .init(primaryButton: .init(title: "立即预订", destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"))),
            tracking: nil
        ),
        LargeCard(
            title: "上海梅赛德斯·奔驰文化中心",
            subTitle: "在 VIP 包厢观赏演唱会，12,000 积分起拍",
            overline: "小标签",
            image: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            destination: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"),
            tag: .init(content: .auction(entryPoints: 12000)),
            enableTierBanner: true,
            tracking: nil
        )
    ]
    
    let section = LargeCardSection(header: .init(title: "LargeCard", cta: "更多", ctaUrl: URL(string: "marriottcn://mobile?fid=sr&m=SHAJW"), tracking: nil), models: models, tracking: nil)
    
    VStack(spacing: .space.xLarge) {
        LargeCardCarousel(section: section)
    }
    .padding(.horizontal, 32)
}
