//
//  QuickActionCardListView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/15.
//

import Foundation
import SwiftUI

struct QuickActionCardSection: NativeContentComponent {
    let type: NativeContent.ComponentType = .quickActionCard
    let header: ComponentHeader?
    var models: [QuickActionCard]
    let tracking: LoyaltySubPageModel.Tracking?
}

struct QuickActionCardListView: View {
    let section: QuickActionCardSection
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(Array(section.models.enumerated()), id: \.offset) { index, card in
                QuickActionCardView(model: card) {
                    trackMerchandisingClick(index: index, card: card)
                }
                .trackMerchandisingLoad(tracking: card.tracking, position: index + 1)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    private func trackMerchandisingClick(index: Int, card: QuickActionCard) {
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

#Preview {
    let quickActionListItemPreviewModels: [QuickActionCard] = [
        .init(
            title: "国泰航空",
            subTitle: "以2:1比例将里程转换为积分",
            destination: nil,
            asset: nil,
            tracking: nil
        ),
        .init(
            title: "MGM Rewards",
            subTitle: "按照10:8比例转换积分",
            destination: nil,
            asset: nil,
            tracking: nil
        ),
        .init(
            title: "American Express Membership Rewards® Membership Rewards®",
            subTitle: "转换会员奖励积分",
            destination: nil,
            asset: nil,
            tracking: nil
        ),
        .init(
            title: "Fliggy 飞猪",
            subTitle: "按照5:1的比例将里程转换为积分 按照5:1的比例将里程转换为积分",
            destination: nil,
            asset: nil,
            tracking: nil
        ),
        .init(
            title: "FlyerTea 飞客豪旅享家积分00英里飞客里程可转换为500点万豪旅享家积分豪旅享家积分00英里飞客里程可转换为500点万豪旅享家积分",
            subTitle: "每10,000英里飞客里程可转换为500点万豪旅享家积分00英里飞客里程可转换为500点万豪旅享家积分",
            destination: nil,
            asset: nil,
            tracking: nil
        )
    ]
    
    let section = QuickActionCardSection(header: .init(title: "QuickAction", cta: "更多", ctaUrl: nil, tracking: nil), models: quickActionListItemPreviewModels, tracking: nil)
    QuickActionCardListView(section: section)
        .padding(.horizontal, .space.xLarge)
}
