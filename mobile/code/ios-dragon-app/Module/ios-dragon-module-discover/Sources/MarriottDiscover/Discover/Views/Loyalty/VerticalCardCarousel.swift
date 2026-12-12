//
//  VerticalCardCarousel.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/16.
//

import SwiftUI
import CommonUI


struct VerticalCardSection: NativeContentComponent {
    let type: NativeContent.ComponentType = .verticalCard
    let header: ComponentHeader?
    var models: [VerticalCard]
    let tracking: LoyaltySubPageModel.Tracking?
}

struct VerticalCardCarousel: View {
    let section: VerticalCardSection
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(Array(section.models.enumerated()), id: \.offset) { index, card in
                VerticalCardView(model: card) {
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
    
    private func trackMerchandisingClick(index: Int, card: VerticalCard) {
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

#Preview(traits: .discover) {
    VerticalCardCarousel(section: .init(header: .init(title: "VerticalCard", cta: "更多", ctaUrl: nil, tracking: nil), models: [
            VerticalCard(
                title: "购买积分",
                subTitle: "使用积分",
                image: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429".toUrl(),
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagIcon: "https://img.icons8.com/ios-filled/100/000000/home.png".toUrl(),
                tagTitle: "标签",
                tracking: nil
            ),
            VerticalCard(
                title: "畅享旅行，陆空皆可",
                subTitle: "使用积分支付航空出行和汽车租赁费用",
                image:  "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429".toUrl(),
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagTitle: "Trending",
                tracking: nil
            ),
            VerticalCard(
                title: "汽车租赁",
                subTitle: "使用积分租车",
                image: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429".toUrl(),
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagIcon: nil,
                tagTitle: nil,
                tracking: nil
            ),
            VerticalCard(
                title: "航空里程航空里程航空里程",
                subTitle: "积分兑换航空里程",
                image: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429".toUrl(),
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagIcon: nil,
                tagTitle: nil,
                tracking: nil
            )
        ], tracking: nil)
    )
    .padding(.horizontal, 32)
}

