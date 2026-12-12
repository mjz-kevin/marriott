//
//  CobrandCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/21.
//

import SwiftUI
import CommonUI

// MARK: - Model

struct CobrandCard: NativeContentComponent {
    let type: NativeContent.ComponentType = .cobrand
    var header: ComponentHeader? = nil
    let title: String
    let subTitle: String
    let image: URL?
    let callToAction: CallToAction
    let tracking: LoyaltySubPageModel.Tracking?

    struct CallToAction {
        let title: String?
        let destination: URL?
    }
}

// MARK: - View

struct CobrandCardView: View {
    @Environment(\.openURL) private var openURL
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    let model: CobrandCard
    let index: Int

    var body: some View {
        CreditCardLargeView(
            imageContent: {
                DiscoverImageView(url: model.image)
            },
            headlineTitle: model.title,
            caption: model.subTitle,
            actionText: model.callToAction.title,
            action: handleCTA
        )
    }

    private func handleCTA() {
        if let url = model.callToAction.destination {
            openURL(url)
        }
        trackMerchandisingClick()
    }
    
    private func trackMerchandisingClick() {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: model.tracking?.lane,
            tracking: .init(
                analyticsName: model.tracking?.msg,
                analyticsCategory: model.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

// MARK: - Preview

#Preview("Cobrand Card") {
    ScrollView {
        VStack(spacing: 20) {
            CobrandCardView(
                model: CobrandCard(
                    title: "万豪旅享家信用卡",
                    subTitle: "三种卡别，畅享精彩旅行 条款适用。",
                    image: LoyaltySubPageModel.commonIcon,
                    callToAction: .init(title: "立即申请", destination: URL(string: "https://www.marriott.com")),
                    tracking: nil
                ),
                index: 0
            )

            CobrandCardView(
                model: CobrandCard(
                    title: "Marriott Bonvoy Credit Card",
                    subTitle: "Earn rewards on every stay. Terms apply.",
                    image: LoyaltySubPageModel.commonIcon,
                    callToAction: .init(title: "Learn More", destination: "marriottcn://mobile?fid=home".toUrl()),
                    tracking: nil
                ),
                index: 0
            )
        }
    }
}
