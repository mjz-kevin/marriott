//
//  QuickActionCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/15.
//

import Foundation
import SwiftUI
import CommonUI
import CommonData
import Common

struct QuickActionCard {
    enum Asset {
        case icon(URL?)
        case image(URL?)
    }

    let title: String
    let subTitle: String?
    let destination: URL?
    let asset: Asset?
    let tracking: LoyaltySubPageModel.Tracking?
}

struct QuickActionCardView: View {
    private enum Constants {
        static let iconContainerSize: CGFloat = 64
        static let iconBorderWidth: CGFloat = 8
    }
    
    let model: QuickActionCard
    var onClicked: (() -> Void)? = nil
    @Environment(\.openURL) private var openURL
    @Environment(SharedEnvironment.self) private var sharedEnvironment
    
    private var loyaltyTier: LoyaltyTier {
        sharedEnvironment.loyaltyInfo?.tierLevel ?? .member
    }
    
    private var imageURL: URL? {
        switch model.asset {
        case .icon(let url), .image(let url): url
        default: nil
        }
    }
    
    private var isIcon: Bool {
        switch model.asset {
        case .icon(_): true
        default: false
        }
    }
    
    private var iconSize: CGFloat {
        isIcon ? .spaceRole.iconDefault : Constants.iconContainerSize
    }
    
    var body: some View {
        Button {
            if let url = model.destination {
                openURL(url)
            }
            onClicked?()
        } label: {
            HStack(alignment: .center, spacing: .space.medium) {
                leadingImage

                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(model.title)
                        .textStyle(.subtitleSmall)
                        .fontWeight(.medium)
                        .foregroundStyle(.theme.text.default)

                    if let subTitle = model.subTitle {
                        Text(subTitle)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
                .lineLimit(2)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.vertical, .space.small)
        }
        .buttonStyle(.plain)
    }

    @ViewBuilder
    private var leadingImage: some View {
        StandardCard(cardType: .type5()) {
            Group {
                DiscoverImageView(url: imageURL) { phase in
                    Group {
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .renderingMode(isIcon ? .template : .original)
                                .aspectRatio(contentMode: .fill)
                        default:
                            SkeletonImage()
                        }
                    }
                }
                .frame(width: iconSize, height: iconSize)
                .foregroundStyle(loyaltyTier.highlightColor())
            }
            .frame(width: Constants.iconContainerSize, height: Constants.iconContainerSize)
            .clipShape(Circle())
            .overlay {
                Circle()
                    .strokeBorder(.theme.background.content, lineWidth: Constants.iconBorderWidth)
            }
        }
    }
}

#Preview {
    QuickActionCardView(model: QuickActionCard(title: "American Express Membership Rewards ®️", subTitle: "转换会员奖励积分", destination:  "https://www.apple.com.cn".toUrl(), asset: .image(LoyaltySubPageModel.commonImages[1]), tracking: nil))
    
    QuickActionCardView(model: QuickActionCard(title: "American Express Membership Rewards ®️", subTitle: "转换会员奖励积分", destination: nil, asset: nil, tracking: nil))
}
