//
//  ThemedCardCarousel.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/20.
//

import SwiftUI
import CommonUI


struct ThemedCardSection: NativeContentComponent {
    let type: NativeContent.ComponentType = .themedCard
    let header: ComponentHeader?
    var models: [ThemedCard]
    let tracking: LoyaltySubPageModel.Tracking?
}

struct ThemedCardCarousel: View {
    let section: ThemedCardSection
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(Array(section.models.enumerated()), id: \.offset) { index, card in
                ThemedCardView(model: card) {
                    trackMerchandisingClick(index: index, card: card)
                }
                .trackMerchandisingLoad(tracking: card.tracking, position: index + 1)
            }
        }
        .scrollTargetBehavior(.viewAligned)
        .scrollClipDisabled()
        .contentMargins(.horizontal, .space.xLarge, for: .scrollContent)
        .padding(.horizontal, -.space.xLarge)
    }
    
    private func trackMerchandisingClick(index: Int, card: ThemedCard) {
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

// MARK: - Previews
#Preview("Carousel — scrollable") {
    let section = ThemedCardSection(header: .init(title: "ThemedCard", cta: nil, ctaUrl: nil, tracking: nil), models: [
        ThemedCard(style: .coral, title: "花式玩转万豪旅享家",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
        ThemedCard(style: .green, title: "会员权益全盘点会员权益全盘点",
                   subTitle: "",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
        ThemedCard(style: .white, title: "现金+积分",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
        ThemedCard(style: .blue, title: "积分兑换指南",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
        ThemedCard(style: .yellow, title: "积分玩法攻略",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
    ], tracking: nil)
    ThemedCardCarousel(section: section)
        .padding(.horizontal, 32)
}

#Preview("Carousel — two cards") {
    let section = ThemedCardSection(header: .init(title: "ThemedCard", cta: nil, ctaUrl: nil, tracking: nil), models: [
        ThemedCard(style: .coral, title: "卡片标题 A",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
        ThemedCard(style: .green, title: "卡片标题 B",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
    ], tracking: nil)

    ThemedCardCarousel(section: section)
        .padding(.horizontal, 32)
}

#Preview("Carousel — single card") {
    let section = ThemedCardSection(header: .init(title: "ThemedCard", cta: nil, ctaUrl: nil, tracking: nil), models:[
        ThemedCard(style: .blue, title: "仅一张卡片",
                   subTitle: "描述文字",
                   iconURL: URL(string: "bundleimage:///icon_tab_loyalty")),
    ], tracking: nil)

    ThemedCardCarousel(section: section)
        .padding(.horizontal, 32)
}

#Preview("Carousel — long content") {
    let section = ThemedCardSection(header: .init(title: "ThemedCard", cta: nil, ctaUrl: nil, tracking: nil), models:[
        ThemedCard(
            style: .yellow,
            title: "一个非常长的标题会被截断显示",
            subTitle: "描述文字可能会超过一行并在第二行展示"
        ),
        ThemedCard(
            style: .white,
            title: "短标题",
            subTitle: ""
        ),
        ThemedCard(
            style: .coral,
            title: "卡片标题",
            subTitle: "描述文字"
        )
    ], tracking: nil)

    ThemedCardCarousel(section: section)
        .padding(.horizontal, 32)
}
