//
//  GiftCardPreviewView.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/1.
//

import SwiftUI
import Common
import CommonUI

enum GiftCardPreviewMode {
    case compact
    case detail
}

struct GiftCardPreviewView: View {
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.colorScheme) private var colorScheme

    let giftCard: GiftCard
    var mode: GiftCardPreviewMode = .compact
    var isLoading: Bool = false
    var showsStackBorder: Bool = false
    var showsStatus: Bool = true
    var showsPromotionalLabel: Bool = true
    var accessibilityIdentifierPrefix: String = "giftCardPreview"

    private var displayStatus: GiftCardDisplayStatus {
        giftCard.displayStatus
    }

    private enum Metrics {
        static let cardAspectRatio: CGFloat = 338.0 / 212.0
        static let statusTopPadding: CGFloat = 19
        static let bottomContentBottomPadding: CGFloat = 20
        static let pillHeight: CGFloat = 20
        static let pillLoadingWidth: CGFloat = 64
        static let labelFontSize: CGFloat = 12
        static let labelLineHeight: CGFloat = 12
        static let lockIconSize: CGFloat = 12
        static let loadingBalanceWidth: CGFloat = 78
        static let loadingBalanceHeight: CGFloat = 24
        static let balanceDetailSpacing: CGFloat = 2
        static let balanceCompactSpacing: CGFloat = 6
        static let balanceMinimumScaleFactor: CGFloat = 0.75
        static let expirationTextLightOpacity: Double = 0.75
        static let statusBorderOpacity: Double = .opacity.p10
        static let balanceDetailTextHeight: CGFloat = 30
        static let balanceCompactTextHeight: CGFloat = 26
    }

    var body: some View {
        ZStack {
            cardBackground
            cardContent
        }
        .frame(maxWidth: .infinity)
        .aspectRatio(Metrics.cardAspectRatio, contentMode: .fit)
        .clipShape(cardShape)
        .overlay {
            if showsStackBorder {
                cardShape
                    .strokeBorder(
                        LinearGradient(
                            stops: [
                                .init(color: Color.white.opacity(0.5), location: 0),
                                .init(color: Color.white.opacity(0.22), location: 0.15),
                                .init(color: Color.white.opacity(0.1), location: 1),
                            ],
                            startPoint: .top,
                            endPoint: .bottom
                        ),
                        lineWidth: 1
                    )
            }
        }
        .shadow(type: .shadow02)
        .accessibilityIdentifier(accessibilityIdentifierPrefix)
    }

    private var cardContent: some View {
        ZStack(alignment: .topTrailing) {
            VStack(spacing: 0) {
                Spacer(minLength: SpaceToken.spaceLarge.size)

                bottomContent
                    .padding(bottomContentInsets)
            }

            statusPill
                .frame(maxWidth: .infinity, alignment: .topLeading)
                .padding(statusContentInsets)

            giftCardBalanceView
                .padding(.top, with: .spaceLarge)
                .padding(.trailing, with: .spaceLarge)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
    }

    @ViewBuilder
    private var bottomContent: some View {
        ZStack(alignment: .bottom) {
            promotionalPill
                .frame(maxWidth: .infinity, alignment: .bottomLeading)
            if isLoading {
                expirationText
                    .shimmer(type: .textInverse)
                    .frame(maxWidth: .infinity, alignment: .bottomTrailing)
            } else {
                expirationText
                    .frame(maxWidth: .infinity, alignment: .bottomTrailing)
            }
        }
    }

    @ViewBuilder
    private var statusPill: some View {
        if showsStatus, let status = displayStatus.statusText {
            if isLoading {
                Rectangle()
                    .fill(.clear)
                    .frame(width: Metrics.pillLoadingWidth, height: Metrics.pillHeight)
                    .shimmer(type: .textInverse)
            } else {
                HStack(spacing: SpaceToken.spaceSmall.size) {
                    if displayStatus == .locked {
                        Image.icon(.loyalty(type: .gift_card_lock))
                            .renderingMode(.original)
                            .resizable()
                            .scaledToFit()
                            .frame(width: Metrics.lockIconSize, height: Metrics.lockIconSize)
                    }
                    
                    statusText(status)
                }
                .foregroundStyle(statusForegroundColor)
                .padding(.horizontal, with: .spaceMedium)
                .frame(height: Metrics.pillHeight)
                .background(statusBackgroundColor)
                .clipShape(Capsule())
                .overlay {
                    Capsule()
                        .stroke(statusBorderColor, lineWidth: .borderWidth.thin)
                }
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Status")
            }
        }
    }

    private func statusText(_ status: LocalizedStringResource) -> some View {
        Text(status)
            .font(cardLabelFont)
            .lineSpacing(0)
            .lineLimit(1)
            .frame(height: Metrics.labelLineHeight, alignment: .center)
    }

    @ViewBuilder
    private var giftCardBalanceView: some View {
        if let amount = giftCard.displayBalanceAmountNumberText {
            if mode == .detail {
                if isLoading {
                    Rectangle()
                        .fill(.clear)
                        .frame(width: Metrics.loadingBalanceWidth, height: Metrics.loadingBalanceHeight)
                        .shimmer(type: .textInverse)
                } else {
                    VStack(alignment: .trailing, spacing: Metrics.balanceDetailSpacing) {
                        balanceAmountText(amount)
                        currencyCodeText
                    }
                }
            } else {
                HStack(alignment: .lastTextBaseline, spacing: Metrics.balanceCompactSpacing) {
                    balanceAmountText(amount)
                    currencyCodeText
                }
            }
        }
    }

    private func balanceAmountText(_ amount: String) -> some View {
        HStack(alignment: .lastTextBaseline, spacing: 0) {
            Text(verbatim: "$")
                .textStyle(balanceTextStyle)
                .frame(height: balanceTextHeight, alignment: .bottom)
                .foregroundStyle(balanceTextColor)
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)CurrencySymbol")

            Text(amount)
                .textStyle(balanceTextStyle)
                .monospacedDigit()
                .frame(height: balanceTextHeight, alignment: .bottom)
                .foregroundStyle(balanceTextColor)
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Balance")
        }
        .minimumScaleFactor(Metrics.balanceMinimumScaleFactor)
        .lineLimit(1)
    }

    private var currencyCodeText: some View {
        Text(verbatim: currencyText)
            .font(cardLabelFont)
            .kerning(0)
            .frame(height: Metrics.labelLineHeight, alignment: .bottom)
            .foregroundStyle(balanceTextColor)
            .multilineTextAlignment(.trailing)
            .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Currency")
    }

    @ViewBuilder
    private var promotionalPill: some View {
        if showsPromotionalLabel, giftCard.isPromotional {
            Text(.GiftCards.giftCardsPromotionalLabel)
                .font(cardLabelFont)
                .kerning(0)
                .lineLimit(1)
                .frame(height: Metrics.labelLineHeight, alignment: .center)
                .foregroundStyle(promotionalTextColor)
                .padding(.horizontal, with: .spaceMedium)
                .frame(height: Metrics.pillHeight)
                .background(statusBackgroundColor)
                .clipShape(Capsule())
                .overlay {
                    Capsule()
                        .stroke(statusBorderColor, lineWidth: .borderWidth.thin)
                }
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Promotional")
        }
    }

    @ViewBuilder
    private var expirationText: some View {
        if let expirationText = giftCard.displayExpirationDateText {
            Text(.GiftCards.giftCardsValidUntil(expirationText))
                .font(cardLabelFont)
                .kerning(0)
                .frame(height: Metrics.labelLineHeight, alignment: .bottom)
                .lineLimit(1)
                .foregroundStyle(expirationTextColor)
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Expiration")
        }
    }

    private var cardBackground: some View {
        Image(backgroundAssetName, bundle: .module)
            .resizable()
            .scaledToFill()
            .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Background")
    }

    private var cardShape: RoundedRectangle {
        RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
    }

    private var statusContentInsets: EdgeInsets {
        EdgeInsets(top: Metrics.statusTopPadding, leading: SpaceToken.spaceLarge.size, bottom: 0, trailing: 0)
    }

    private var bottomContentInsets: EdgeInsets {
        EdgeInsets(top: 0, leading: SpaceToken.spaceLarge.size, bottom: Metrics.bottomContentBottomPadding, trailing: SpaceToken.spaceLarge.size)
    }

    private var currencyText: String {
        giftCard.cardCurrency ?? "USD"
    }

    private var backgroundAssetName: String {
        displayStatus.usesUnavailableBackground
            ? "GiftCards/GiftCard Unavailable BG"
            : "GiftCards/GiftCard Available BG"
    }

    private var expirationTextColor: Color {
        colorScheme == .dark ? ColorPaletteToken.Standard.neutral40.colorValue : ColorPaletteToken.Standard.base20.colorValue.opacity(Metrics.expirationTextLightOpacity)
    }

    private var balanceTextColor: ThemeStyle {
        displayStatus.isDimmed ? .theme.text.navDisabled : .theme.text.defaultReverse
    }

    private var balanceTextStyle: TextStyleModifier.Style {
        mode == .detail ? .titleSmall : .subtitleExtraLarge
    }

    private var balanceTextHeight: CGFloat {
        mode == .detail ? Metrics.balanceDetailTextHeight : Metrics.balanceCompactTextHeight
    }

    private var cardLabelFont: Font {
        .marriott(name: .notoSansSC_Medium, size: Metrics.labelFontSize)
    }

    private var promotionalTextColor: Color {
        colorScheme == .dark ? ColorPaletteToken.Supplemental.alert50.colorValue : ColorPaletteToken.Supplemental.alert55.colorValue
    }

    private var statusForegroundColor: ThemeStyle {
        switch displayStatus {
        case .expiringSoon:
            return .theme.text.toastButton
        case .active, .inactive, .other:
            return .theme.text.defaultReverse
        case .locked, .usedUp, .expired, .lost:
            return .theme.text.navDisabled
        }
    }

    private var statusBackgroundColor: Color {
        if colorScheme == .dark {
            Color(uiColor: colorTheme.backgroundColor.bonvoyWhite.lightColor)
        } else {
            Color(uiColor: colorTheme.backgroundColor.baseBackgroundInverse.lightColor)
        }
    }

    private var statusBorderColor: Color {
        displayStatus.isDisplayable ? Color.black.opacity(Metrics.statusBorderOpacity) : .clear
    }

}

#Preview("Gift Card Preview", traits: .loyalty, .chinese) {
    GiftCardPreviewView(
        giftCard: GiftCard(
            cardType: .existing,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: .active,
            certificateBalance: 100,
            certificateExpirationDate: "2026-06-10",
            hasHoldNotLost: false,
            isStoredValue: true,
            message: nil,
            senderName: nil,
            serialNumber: "260620914",
            cardSeen: true
        )
    )
    .padding()
}

#Preview("Gift Card - Expiring Soon Dark", traits: .loyalty, .chinese) {
    GiftCardPreviewView(
        giftCard: GiftCard(
            cardType: .existing,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: .active,
            certificateBalance: 100,
            certificateExpirationDate: "2026-06-10",
            hasHoldNotLost: false,
            isStoredValue: false,
            message: nil,
            senderName: nil,
            serialNumber: "260620914",
            cardSeen: true
        )
    )
    .padding()
    .preferredColorScheme(.dark)
}

#Preview("Gift Card Detail - Dark", traits: .loyalty, .chinese) {
    GiftCardPreviewView(
        giftCard: GiftCard(
            cardType: .new,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: .active,
            certificateBalance: 105.88,
            certificateExpirationDate: "2026-06-10",
            hasHoldNotLost: false,
            isStoredValue: false,
            message: "Gift",
            senderName: nil,
            serialNumber: "260620914",
            cardSeen: false
        ),
        mode: .detail
    )
    .padding()
    .preferredColorScheme(.dark)
}
