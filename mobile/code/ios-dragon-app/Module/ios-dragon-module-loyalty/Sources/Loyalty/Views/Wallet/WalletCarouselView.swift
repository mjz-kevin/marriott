//
//  WalletCarouselView.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonUI

struct WalletCarouselView: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.analytics) private var analytics

    private var displayGiftCards: [GiftCard] {
        loyaltyEnvironment.giftCardWalletSummary.walletLists.displayCards(includingUnavailable: false)
    }

    private var isCarouselScrollEnabled: Bool {
        !displayGiftCards.isEmpty
    }

    var body: some View {
        if let guestInformation = loyaltyEnvironment.guestInformation {
            walletCardCarousel(guestInformation: guestInformation)
        }
    }

    private func walletCardCarousel(guestInformation: GuestInformation) -> some View {
        let tier = loyaltyEnvironment.currentTier ?? guestInformation.loyaltyTier
        return ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(spacing: SpaceToken.spaceLarge.size) {
                memberCardCarouselPage(guestInformation: guestInformation, tier: tier)
                    .containerRelativeFrame(.horizontal)

                ForEach(Array(displayGiftCards.enumerated()), id: \.element.id) { index, giftCard in
                    WalletGiftCardCarouselPage(giftCard: giftCard, index: index)
                        .containerRelativeFrame(.horizontal)
                }
            }
            .scrollTargetLayout()
        }
        .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
        .scrollTargetBehavior(.viewAligned)
        .scrollDisabled(!isCarouselScrollEnabled)
        .accessibilityIdentifier("walletMemberCardCarousel")
    }

    private func memberCardCarouselPage(
        guestInformation: GuestInformation,
        tier: LoyaltyTier
    ) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            WalletMemberCardPage(
                guestInformation: guestInformation,
                tier: tier,
                onTap: openMemberQRCode
            )
            WalletCarouselActionButton(
                icon: .loyalty(type: .wallet_qr_code),
                title: LocalizedStringResource.Loyalty.walletShowMemberCode,
                accessibilityIdentifier: "walletShowMemberCodeButton",
                action: {
                    analytics.track(event: LoyaltyAnalytics.WalletDetail.QRCodeCTA)
                    openMemberQRCode()
                }
            )
            .padding(.top, with: .spaceDemiLarge)
            .padding(.bottom, with: .spaceXLarge)
        }
    }

    private func openMemberQRCode() {
        loyaltyEnvironment.showLoyaltyCard = true
    }
}

// MARK: - Gift card carousel page

struct WalletGiftCardCarouselPage: View {
    let giftCard: GiftCard
    let index: Int

    @State private var isShowingDetailWithUse = false

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            NavigationLink {
                GiftCardDetailScreen(giftCard: giftCard)
            } label: {
                GiftCardPreviewView(
                    giftCard: giftCard,
                    mode: .detail,
                    showsPromotionalLabel: false,
                    accessibilityIdentifierPrefix: "walletGiftCardCarousel\(index)"
                )
            }
            .buttonStyle(.plain)
            .accessibilityIdentifier("walletGiftCardCarouselItem\(index)")

            WalletCarouselActionButton(
                icon: .hospitality(type: .gift),
                title: .GiftCards.giftCardsDetailUseButton,
                accessibilityIdentifier: "walletUseGiftCardButton\(index)",
                action: {
                    isShowingDetailWithUse = true
                }
            )
            .padding(.top, with: .spaceDemiLarge)
            .padding(.bottom, with: .spaceXLarge)
        }
        .navigationDestination(isPresented: $isShowingDetailWithUse) {
            GiftCardDetailScreen(giftCard: giftCard, presentUseFlowOnAppear: true)
        }
    }
}

// MARK: - Carousel action button

struct WalletCarouselActionButton: View {
    @Environment(\.colorTheme) private var colorTheme
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment

    let icon: Icon
    let title: LocalizedStringResource
    let accessibilityIdentifier: String
    let action: () -> Void

    var body: some View {
        label
            .contentShape(Rectangle())
            .onTapGesture(perform: action)
            .accessibilityIdentifier(accessibilityIdentifier)
    }

    private var label: some View {
        HStack(spacing: SpaceToken.spaceMedium.size) {
            Image(icon: icon)
                .renderingMode(.template)
                .resizable()
            .scaledToFit()
            .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
            .foregroundStyle((loyaltyEnvironment.currentTier ?? .member).iconColor(in: colorTheme))

            Text(title)
                .textStyle(.subtitleMedium)
            Spacer(minLength: 0)
        }
        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
        .padding(.horizontal, .spaceRole.cardMarginDefault)
        .frame(maxWidth: .infinity, minHeight: 56, maxHeight: 56, alignment: .leading)
        .background(colorTheme.backgroundColor.cardBackground.colorValue)
        .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
        .overlay {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
                .strokeBorder(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
        }
        .shadow(type: .shadow02)
    }
}

// MARK: - Member card page

struct WalletMemberCardPage: View {
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.analytics) private var analytics

    let guestInformation: GuestInformation
    let tier: LoyaltyTier
    let onTap: () -> Void

    private var profile: GuestProfile { guestInformation.guestProfile }

    private var inverse: Color { colorTheme.textColor.defaultTextInverse.colorValue }

    private let cardCornerRadius = BorderStyleModifier.BorderRadius.borderRadiusLarge.radius

    var body: some View {
        cardContent
            .padding(with: .demiXLarge)
            .frame(maxWidth: .infinity, alignment: .leading)
            .aspectRatio(338 / 212, contentMode: .fit)
            .background {
                walletCardBackground
            }
            .overlay(alignment: .topLeading) {
                walletBonvoyLogoOverlay
            }
            .overlay(alignment: .bottomLeading) {
                if tier == .ambassador || tier == .titanium {
                    walletConnectorOverlay
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: cardCornerRadius))
            .overlay {
                RoundedRectangle(cornerRadius: cardCornerRadius)
                    .strokeBorder(Color.white.opacity(0.2), lineWidth: 1)
            }
            .shadow(type: .shadow02)
            .onTapGesture(perform: {
                analytics.track(event: LoyaltyAnalytics.WalletDetail.memberCardCTA)
                onTap()
            })
            .accessibilityIdentifier("walletMemberCard")
    }

    private var walletCardBackground: some View {
        LoyaltyGradientView(
            tier: tier,
            ratio: .oneToOne
        )
    }

    private var walletBonvoyLogoOverlay: some View {
        Image(icon: .loyalty(type: .wallet_logo))
            .resizable()
            .aspectRatio(contentMode: .fit)
            .frame(height: 10)
            .blendMode(.overlay)
            .padding(.top, SpaceToken.demiXLarge.size)
            .padding(.leading, SpaceToken.demiXLarge.size)
            .accessibilityIdentifier("walletBonvoyLogo")
    }

    private var walletConnectorOverlay: some View {
        Image(icon: .loyalty(type: .wallet_connector))
            .resizable()
            .aspectRatio(contentMode: .fit)
            .frame(height: 110)
            .blendMode(.overlay)
            .padding(.leading, -SpaceToken.spaceMedium.size)
            .accessibilityIdentifier("walletConnector")
    }

    private var cardContent: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .firstTextBaseline, spacing: SpaceToken.spaceSmall.size) {
                Text(profile.currentPointsTotal, format: .number)
                    .textStyle(.numericSmall)
                    .monospacedDigit()
                    .foregroundStyle(inverse)
                    .accessibilityIdentifier("walletPointBalance")

                Text(LocalizedStringResource.Loyalty.walletPointsSuffix)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(inverse)
            }
            .padding(.top, with: .spaceDemiLarge)

            Spacer(minLength: SpaceToken.spaceLarge.size)

            HStack(alignment: .bottom, spacing: SpaceToken.spaceMedium.size) {
                VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                    Text(profile.customerNumber)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(inverse)
                        .monospacedDigit()
                        .accessibilityIdentifier("walletMemberNumber")

                    Text(guestInformation.fullName)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(inverse.opacity(0.75))
                        .lineLimit(2)
                        .accessibilityIdentifier("walletMemberName")
                }
                .frame(maxWidth: .infinity, alignment: .leading)

                Text(tier.localizedName)
                    .textStyle(.labelExtraSmall)
                    .multilineTextAlignment(.trailing)
                    .foregroundStyle(inverse.opacity(0.75))
                    .accessibilityIdentifier("walletMemberTier")
            }
        }
    }
}

#Preview("Wallet Carousel", traits: .loyalty, .chinese) {
    WalletCarouselView()
}

#Preview("Wallet Gift Card Carousel Page", traits: .loyalty, .chinese) {
    NavigationStack {
        WalletGiftCardCarouselPage(
            giftCard: GiftCardsPreviewData.walletLists.displayCards(includingUnavailable: false).first!,
            index: 0
        )
        .padding(.horizontal, SpaceToken.spaceXLarge.size)
    }
}
