//
//  VerticalCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/16.
//

import SwiftUI
import CommonUI

// MARK: - Model

struct VerticalCard {
    let title: String
    let subTitle: String
    let image: URL?
    let destination: URL?
    var tagIcon: URL?
    var tagTitle: String?
    let tracking: LoyaltySubPageModel.Tracking?
}

// MARK: - View

struct VerticalCardView: View {
    @Environment(\.openURL) var openURL
    
    let model: VerticalCard
    var onClicked: (() -> Void)? = nil
    
    var body: some View {
        Button {
            if let url = model.destination {
                openURL(url)
            }
            onClicked?()
        } label: {
            SmallVerticalCardView(
                overline: model.title.localizedStringResource,
                title: model.subTitle.localizedStringResource
            ) {
                SmallHeroView(
                    tagIconURL: model.tagIcon,
                    tag: model.tagTitle?.localizedStringResource
                ) {
                    DiscoverImageView(url: model.image)
                }
            } background: {
                DiscoverImageView(url: model.image)
                    .blur(radius: 5)
                    .overlay(.theme.gradientOverlay.default)
            }
            .frame(width: 171, height: 259)
            .environment(\.smallVerticalCardViewBorderColor, .clear)
            .environment(\.smallHeroViewImageOverlayStyle, AnyShapeStyle(.clear))
            .environment(\.smallVerticalCardViewTitleForegroundStyle, AnyShapeStyle(.theme.text.defaultInverse))
            .environment(\.isSmallHeroViewTagStickingEdge, false)
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    HStack(spacing: 16) {
        VerticalCardView(
            model: VerticalCard(
                title: "购买积分",
                subTitle: "使用积分",
                image: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-trips-1"),
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagIcon: nil,
                tagTitle: nil,
                tracking: nil
            )
        )
        VerticalCardView(
            model: VerticalCard(
                title: "畅享旅行，陆空皆可",
                subTitle: "使用积分支付航空出行和汽车租赁费用",
                image: LoyaltySubPageModel.commonImages[1],
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tagIcon: "https://img.icons8.com/ios-filled/100/000000/star.png".toUrl(),
                tagTitle: "Trending",
                tracking: nil
            )
        )
    }
    .padding(.horizontal, 16)
}

