//
//  ThemedCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/20.
//

import SwiftUI
import CommonUI
import Common
import CommonData

// MARK: - Model

struct ThemedCard {

    enum Style: String, CaseIterable {
        case white
        case coral
        case green
        case blue
        case yellow
    }

    enum Action {
        case openDeeplink(URL?)
        case openBottomSheet(redeemId: String?)
    }

    let style: Style
    let title: String
    let subTitle: String
    let iconURL: URL?
    let action: Action?
    let tracking: LoyaltySubPageModel.Tracking?

    init(
        style: Style = .white,
        title: String,
        subTitle: String,
        iconURL: URL? = nil,
        action: Action? = nil,
        header: ComponentHeader? = nil,
        tracking: LoyaltySubPageModel.Tracking? = nil
    ) {
        self.style = style
        self.title = title
        self.subTitle = subTitle
        self.iconURL = iconURL
        self.action = action
        self.tracking = tracking
    }
}

// MARK: - Style Palette

private extension ThemedCard.Style {
    var backgroundColor: some ShapeStyle {
        switch self {
        case .white:  return AnyShapeStyle(.theme.background.bonvoyWhite)
        case .coral:  return AnyShapeStyle(Color(light: 0xFFB995, dark: 0x503A2F))
        case .green:  return AnyShapeStyle(Color(light: 0xCFE0D2, dark: 0x475549))
        case .blue:   return AnyShapeStyle(Color(light: 0xCEDCDF, dark: 0x324B50))
        case .yellow: return AnyShapeStyle(Color(light: 0xFFDAA0, dark: 0x665232))
        }
    }
}

private extension Color {
    init(light: UInt32, dark: UInt32) {
        self = Color(uiColor: UIColor { traits in
            traits.userInterfaceStyle == .dark
                ? UIColor(hex: dark)
                : UIColor(hex: light)
        })
    }
}

private extension UIColor {
    convenience init(hex: UInt32) {
        self.init(
            red:   CGFloat((hex >> 16) & 0xFF) / 255.0,
            green: CGFloat((hex >> 8) & 0xFF) / 255.0,
            blue:  CGFloat(hex & 0xFF) / 255.0,
            alpha: 1.0
        )
    }
}

// MARK: - View

struct ThemedCardView: View {
    @Environment(\.openURL) var openURL
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.openBottomSheet) var openBottomSheet
    @Environment(SharedEnvironment.self) var sharedEnvironment
    @Environment(\.colorTheme) var colorTheme

    let model: ThemedCard
    var onClicked: (() -> Void)? = nil
    let cardWidth: CGFloat = 151
    let cardHeight: CGFloat = 100
    
    private var loyaltyTier: LoyaltyTier {
        sharedEnvironment.loyaltyInfo?.tierLevel ?? .member
    }
    
    private var iconColor: Color {
        if model.style == .white {
            return loyaltyTier.highlightColor()
        }
        return colorTheme.iconColor.iconDefault.colorValue.opacity(0.2)
    }
    
    private func handleClickEvent() {
        switch model.action {
        case .openDeeplink(let url):
            if let url {
                openURL(url)
            }
        case .openBottomSheet(let redeemId):
            openBottomSheet(redeemId)
        case .none:
            break
        }

        onClicked?()
    }

    var body: some View {
        Button {
            handleClickEvent()
        } label: {
            content
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
    }

    private var content: some View {
        ZStack(alignment: .topTrailing) {
            icon
            VStack(alignment: .leading, spacing: .space.small) {
                Spacer()
                Text(model.title)
                    .textStyle(.subtitleSmall)
                    .fontWeight(.medium)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(2)
                    .truncationMode(.tail)

                if !model.subTitle.isEmpty {
                    Text(model.subTitle)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding([.horizontal, .bottom], .space.demiLarge)
        }
        .frame(
            width: cardWidth,
            height: cardHeight,
            alignment: .topLeading
        )
        .background(model.style.backgroundColor)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
        .border(
            .theme.border.card,
            borderStyle: .borderStyleSolid,
            borderWidth: .borderWidthThin,
            borderRadius: .borderRadiusMedium
        )
        .shadow(type: colorScheme == .dark ? .none : .shadow02)
    }

    @ViewBuilder
    private var icon: some View {
        if model.iconURL != nil {
            DiscoverImageView(url: model.iconURL) { phase in
                Group {
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .renderingMode(.template)
                            .aspectRatio(contentMode: .fit)
                    default:
                        Color.clear
                    }
                }
            }
            .frame(width: 40, height: 40)
            .foregroundStyle(iconColor)
            .padding([.top, .trailing], .space.medium)
        }
    }
}

// MARK: - Previews

#Preview("Content variations", traits: .discover) {
    VStack(alignment: .leading, spacing: 12) {
        ThemedCardView(model: ThemedCard(
            style: .coral,
            title: "卡片标题",
            subTitle: "描述文字",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
            action: .openDeeplink("https://www.marriott.com.cn".toUrl())
        ))

        ThemedCardView(model: ThemedCard(
            style: .green,
            title: "会员权益全盘点",
            subTitle: "描述文字会超过一行换行到第二行",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
            action: .openDeeplink("marriottcn://mobile?fid=sr&ct=shanghai".toUrl())
        ))

        ThemedCardView(model: ThemedCard(
            style: .blue,
            title: "一个非常非常长的标题会被截断",
            subTitle: "描述文字",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
            action: .openBottomSheet(redeemId: "123")
        ))

        ThemedCardView(model: ThemedCard(
            style: .yellow,
            title: "花式玩转万豪旅享家积分",
            subTitle: "花式玩转万豪旅享家积分",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
        ))

        ThemedCardView(model: ThemedCard(
            style: .white,
            title: "现金+积分",
            subTitle: "描述文字",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
        ))
        
        ThemedCardView(model: ThemedCard(
            style: .white,
            title: "现金+积分",
            subTitle: "描述文字",
            iconURL: "bundleimage:///icon_tab_loyalty".toUrl(),
        ))
    }
    .padding()
    .frame(maxWidth: .infinity, maxHeight: .infinity)
}
