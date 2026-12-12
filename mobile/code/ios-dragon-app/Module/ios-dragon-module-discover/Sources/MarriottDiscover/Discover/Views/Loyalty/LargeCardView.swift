//
//  LargeCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/24.
//

import SwiftUI
import CommonUI
import Common
import CommonData

// MARK: - Model
struct LargeCard {
    let title: String
    var subTitle: String? = nil
    var overline: String? = nil
    let image: URL?
    let destination: URL?
    var tag: Tag? = nil
    var enableTierBanner: Bool = false
    var buttonsPair: ButtonsPair? = nil
    let tracking: LoyaltySubPageModel.Tracking?

    struct Tag {
        enum Content {
            case regular(title: String, iconURL: URL? = nil)
            case redemption(pointsPerNight: Int)
            case auction(entryPoints: Int)
        }
        let content: Content
    }

    struct ButtonsPair {
        let primaryButton: ButtonItem
        var secondaryButton: ButtonItem? = nil

        struct ButtonItem {
            let title: String
            let destination: URL?
        }
    }
}

// MARK: - Large Card View

struct LargeCardView: View {
    @Environment(\.openURL) private var openURL
    @Environment(SharedEnvironment.self) private var sharedEnvironment

    let model: LargeCard
    var onClicked: (() -> Void)? = nil

    private var cardSize: CGFloat {
        UIScreen.main.bounds.width - .space.xLarge * 2
    }
    
    private var loyaltyTier: LoyaltyTier {
        sharedEnvironment.loyaltyInfo?.tierLevel ?? .member
    }
    
    private var stripText: LocalizedStringResource? {
        switch loyaltyTier {
        case .silver: .Discover.loyaltyTierStripSilver
        case .gold: .Discover.loyaltyTierStripGold
        case .platinum: .Discover.loyaltyTierStripPlatinum
        case .titanium: .Discover.loyaltyTierStripTitanium
        case .ambassador: .Discover.loyaltyTierStripAmbassador
        default: nil
        }
    }
    
    private var showStrip: Bool {
        return model.enableTierBanner && stripText != nil
    }
    
    private var currentPoints: Int {
        sharedEnvironment.loyaltyInfo?.currentPointsBalance ?? 0
    }
    
    private var isImageOnly: Bool {
        model.overline == nil &&
        model.title.isEmpty &&
        model.subTitle == nil &&
        model.buttonsPair == nil &&
        !showStrip
    }
    
    private func numOfNights(pointsPerNight: Int) -> Int? {
        guard pointsPerNight > 0 else { return nil }
        let nights = currentPoints / pointsPerNight
        return nights > 0 ? nights : nil
    }

    private func canAuction(entryPoints: Int) -> Bool {
        guard entryPoints > 0 else { return false }
        return currentPoints >= entryPoints
    }

    var body: some View {
        Button {
            if model.buttonsPair == nil, let url = model.destination {
                openURL(url)
            }
            onClicked?()
        } label: {
            DiscoverImageView(url: model.image)
                .frame(width: cardSize, height: cardSize)
                .overlay(isImageOnly ? AnyShapeStyle(.clear) : AnyShapeStyle(.theme.gradientOverlay.default))
                .overlay(alignment: .topLeading) {
                    tagLayer
                        .padding([.top, .leading], .space.large)
                }
                .overlay(alignment: .bottom) {
                    bottomLayer
                }
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                .shadow(type: .shadow04)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    // MARK: - Tag

    @ViewBuilder
    private var tagLayer: some View {
        if let tag = model.tag {
            switch tag.content {
            case .regular(let title, let iconURL):
                if let icon = iconURL.mappedLocalIcon {
                    OverlayTagView(
                        icon: icon,
                        text: LocalizedStringResource(stringLiteral: title),
                        isFullCornerRadius: true
                    )
                } else {
                    OverlayTagView(
                        iconURL: iconURL,
                        text: LocalizedStringResource(stringLiteral: title),
                        isFullCornerRadius: true
                    )
                }
            case .redemption(let pointsPerNight):
                if let nights = numOfNights(pointsPerNight: pointsPerNight) {
                    OverlayTagView(
                        icon: .system(type: .check),
                        text: "最多可兑换 \(nights) 晚住宿",
                        isFullCornerRadius: true
                    )
                }
            case .auction(let entryPoints):
                if canAuction(entryPoints: entryPoints) {
                    OverlayTagView(
                        icon: .system(type: .check),
                        text: "您的积分已足够参与竞拍",
                        isFullCornerRadius: true
                    )
                }
            }
        }
    }

    // MARK: - Bottom Content

    private var bottomLayer: some View {
        VStack(alignment: .leading, spacing: 0) {
            contentArea
                .background(alignment: .bottom) {
                    if !isImageOnly {
                        Rectangle()
                            .fill(.theme.gradientOverlay.home)
                            .padding(.bottom, showStrip ? -40 : 0)
                    }
                }
            if showStrip, let text = stripText {
                tierStripView(for: text)
            }
        }
    }

    @ViewBuilder
    private var contentArea: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            if let overline = model.overline {
                Text(overline)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .lineLimit(1)
            }
            if !model.title.isEmpty {
                Text(model.title)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .lineLimit(2)
            }
            if let subTitle = model.subTitle {
                Text(subTitle)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .lineLimit(2)
            }
            
            if let buttons = model.buttonsPair {
                buttonsView(for: buttons)
                    .padding(.top, .space.demiLarge)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.space.large)
    }

    // MARK: - Buttons

    @ViewBuilder
    private func buttonsView(for buttons: LargeCard.ButtonsPair) -> some View {
        if let secondary = buttons.secondaryButton {
            HStack(spacing: .space.demiLarge) {
                SecondaryButton(LocalizedStringResource(stringLiteral: secondary.title), type: .smallFill, inverse: true) {
                    if let url = secondary.destination { openURL(url) }
                    onClicked?()
                }
                PrimaryButton(LocalizedStringResource(stringLiteral: buttons.primaryButton.title), type: .smallFill, inverse: true) {
                    if let url = buttons.primaryButton.destination { openURL(url) }
                    onClicked?()
                }
            }
        } else {
            PrimaryButton(LocalizedStringResource(stringLiteral: buttons.primaryButton.title), type: .smallFill, inverse: true) {
                if let url = buttons.primaryButton.destination { openURL(url) }
                onClicked?()
            }
        }
    }

    // MARK: - Loyalty Tier Strip

    private func tierStripView(for stripText: LocalizedStringResource) -> some View {
        Text(stripText)
            .textStyle(.labelExtraSmall)
            .lineLimit(1)
            .foregroundStyle(.theme.text.defaultInverse)
            .frame(maxWidth: .infinity, minHeight: 40, maxHeight: 40, alignment: .center)
            .padding(.horizontal, .space.demiLarge)
            .background { tierBackground(for: loyaltyTier) }
    }

    @ViewBuilder
    private func tierBackground(for tier: LoyaltyTier) -> some View {
        switch tier {
        case .silver:
            ThemeStyle.loyaltyGradient.silver
        case .gold:
            ThemeStyle.loyaltyGradient.gold
        case .platinum:
            ThemeStyle.loyaltyGradient.platinum
        case .titanium:
            ThemeStyle.loyaltyGradient.titanium
        case .ambassador:
            ThemeStyle.loyaltyGradient.ambassador
        default:
            ThemeStyle.loyaltyGradient.member
        }
    }
}


// MARK: - Previews

#Preview("All variants", traits: .discover) {
    let imageURL = LoyaltySubPageModel.commonImages[3]
    let destination = URL(string: "marriottcn://mobile?fid=sr&m=SHAJW")
    
    /// 带 regular 标签（纯文字）
    var withRegularTag: LargeCard {
        LargeCard(
            title: "预订 All-Inclusive by Marriott Bonvoy，或享更多方式购积分",
            subTitle: "探索令人心动的酒店和度假酒店，感受每次旅行的非凡体验",
            overline: "小标题",
            image: imageURL,
            destination: destination,
            tag: .init(content: .regular(title: "卡片标签")),
            tracking: nil
        )
    }

    /// 带 regular 标签（含图标）
    var withRegularTagAndIcon: LargeCard {
        LargeCard(
            title: "最多可兑换 1,784 晚住宿",
            subTitle: "利用积分兑换假租赁，尽情探索下一个目的地",
            overline: "小标签",
            image: imageURL,
            destination: destination,
            tag: .init(content: .regular(
                title: "最多可兑换 1,784 晚住宿",
                iconURL: LoyaltySubPageModel.commonIcon
            )),
            tracking: nil
        )
    }

    /// 单个 CTA 按钮
    var withSingleCTA: LargeCard {
        LargeCard(
            title: "私人住宅租赁",
            subTitle: "选择私人住宅租赁，舒享更多空间、更多隐私、更多积分。",
            overline: "小标签",
            image: imageURL,
            destination: nil,
            buttonsPair: .init(primaryButton: .init(title: "Button", destination: destination)),
            tracking: nil
        )
    }

    /// 两个 CTA 按钮
    var withDoubleCTA: LargeCard {
        LargeCard(
            title: "预订住宿，赚取积分",
            subTitle: "每 1 元元消费可获取最高达 10 点积分",
            overline: "小标签",
            image: imageURL,
            destination: nil,
            tag: .init(content: .regular(title: "卡片标签")),
            buttonsPair: .init(
                primaryButton: .init(title: "立即预订", destination: destination),
                secondaryButton: .init(title: "查看详情", destination: destination)
            ),
            tracking: nil
        )
    }

    /// 会员专属条带
    var withLoyaltyStrip: LargeCard {
        LargeCard(
            title: "预订住宿，赚取积分",
            subTitle: "每 1 元消费可获取最高达 10 点积分每 1 元消费可获取最高达 10 点积分每 1 元消费可获取最高达 10 点积分",
            overline: "小标签",
            image: imageURL,
            destination: nil,
            tag: .init(content: .regular(title: "卡片标签")),
            enableTierBanner: true,
            buttonsPair: .init(
                primaryButton: .init(title: "立即预订", destination: destination),
                secondaryButton: .init(title: "查看详情", destination: destination)
            ),
            tracking: nil
        )
    }
    
    ScrollView {
        VStack(spacing: .space.xLarge) {
            LargeCardView(model: withRegularTag)
            LargeCardView(model: withRegularTagAndIcon)
            LargeCardView(model: withSingleCTA)
            LargeCardView(model: withDoubleCTA)
            LargeCardView(model: withLoyaltyStrip)
        }
        .padding(.horizontal, .space.xLarge)
    }
}
