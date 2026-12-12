//
//  GiftCardsScreen.swift
//  Loyalty
//
//  Created by czhan767 on 2026/5/27.
//

import SwiftUI
import Common
import CommonUI
import CommonData
import UXL

private enum GiftCardsContentState {
    case emailRequired
    case addGiftCard
    case hasGiftCards
}

struct GiftCardsScreen: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.appConfig) private var appConfig
    @Environment(\.openURL) private var openURL
    
    var shouldPresentNudge: Bool = false

    @State private var webURL: URL?
    @State private var showAddGiftCardSheet = false
    @State private var pendingSuccessGiftCard: GiftCard?
    @State private var addedGiftCardForSuccess: GiftCard?

    private var giftCardWalletSummary: GiftCardWalletSummary {
        loyaltyEnvironment.giftCardWalletSummary
    }

    private var hasEmail: Bool {
        loyaltyEnvironment.hasRegisteredEmail
    }

    private var contentState: GiftCardsContentState {
        if !hasEmail {
            return .emailRequired
        }
        if giftCardWalletSummary.totalCount > 0 {
            return .hasGiftCards
        }
        return .addGiftCard
    }
    
    private var sectionDivider: some View {
        colorTheme.backgroundColor.baseBackground.colorValue
            .frame(height: SpaceToken.spaceDemiLarge.size)
            .frame(maxWidth: .infinity)
            .accessibilityIdentifier("giftCardsSectionDivider")
    }

    var body: some View {
        TrackableScrollView(title: .GiftCards.giftCardsScreenTitle) {
            VStack(alignment: .leading, spacing: 0) {
                VStack(alignment: .leading, spacing: SpaceToken.spaceDemiLarge.size) {
                    primaryContentSection
                    buyGiftCardSection
                }
                .padding(.horizontal, SpaceToken.spaceXLarge.size)
                .padding(.vertical, SpaceToken.spaceLarge.size)

                sectionDivider

                GiftCardsFAQSection()
                    .padding(.horizontal, SpaceToken.spaceXLarge.size)
                    .padding(.bottom, SpaceToken.spaceLarge.size)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(colorTheme.backgroundColor.contentBackground.colorValue)
            }
        }
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button {
                    handleAddGiftCardAction()
                } label: {
                    Image(icon: .loyalty(type: .add_gift_card))
                }
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                .buttonStyle(.plain)
                .trackInteractionAnalytics(for: .onTap) {
                    LoyaltyAnalytics.GiftCardHomepage.addCardIconCTA
                }
                .accessibilityIdentifier("giftCardsAddToolbarButton")
            }
            
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
        .sheetAdaptable(isPresented: $showAddGiftCardSheet, onDismiss: presentSuccessSheetIfNeeded) {
            AddGiftCardBottomSheet(
                onClose: { showAddGiftCardSheet = false },
                onCardAdded: { giftCard in
                    showAddGiftCardSheet = false
                    guard giftCard.isDisplayable else { return }
                    pendingSuccessGiftCard = giftCard
                    loyaltyEnvironment.markGiftCardsViewed()
                }
            )
        }
        .sheetAdaptable(item: $addedGiftCardForSuccess) { giftCard in
            AddGiftCardSuccessBottomSheet(
                giftCard: giftCard,
                onConfirm: { addedGiftCardForSuccess = nil }
            )
        }
        .presentGiftCardNudge(shouldPresentNudge: shouldPresentNudge, loyaltyEnvironment: loyaltyEnvironment)
        .onAppear {
            loyaltyEnvironment.markGiftCardsViewed()
        }
        .hideBonvoyTabBar()
        .background {
            colorTheme.backgroundColor.contentBackground.colorValue
                .ignoresSafeArea(edges: .bottom)
        }
        .trackViewAnalytics(for: .onAppear) {
            LoyaltyAnalytics.GiftCardHomepage.screenViewed
        }
    }

    @ViewBuilder
    private var primaryContentSection: some View {
        switch contentState {
        case .emailRequired:
            setupEmailSection
        case .addGiftCard:
            addGiftCardSection
        case .hasGiftCards:
            GiftCardsListView(walletLists: giftCardWalletSummary.walletLists)
        }
    }

    private var setupEmailSection: some View {
        VStack(spacing: SpaceToken.spaceLarge.size) {
            Image(icon: .system(type: .mail))
                .renderingMode(.template)
                .resizable()
                .scaledToFit()
                .frame(width: 24, height: 24)
                .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                .accessibilityIdentifier("giftCardsEmailRequiredIcon")

            Text(.GiftCards.giftCardsEmailRequiredTitle)
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                .multilineTextAlignment(.center)
                .accessibilityIdentifier("giftCardsEmailRequiredTitle")

            Text(.GiftCards.giftCardsEmailRequiredMessage)
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                .multilineTextAlignment(.center)
                .accessibilityIdentifier("giftCardsEmailRequiredMessage")

            PrimaryButton(.GiftCards.giftCardsSetupEmailButton, type: .small) {
                loyaltyEnvironment.navigateToEditProfileScreenFromGiftCard()
            }
            .accessibilityIdentifier("giftCardsSetupEmailButton")
        }
        .giftCardsDashedSectionStyle(colorTheme: colorTheme)
        .accessibilityIdentifier("giftCardsEmailRequiredSection")
    }

    private var addGiftCardSection: some View {
        VStack(spacing: SpaceToken.spaceLarge.size) {
            Image(icon: .hospitality(type: .gift))
                .renderingMode(.template)
                .resizable()
                .scaledToFit()
                .frame(width: 24, height: 24)
                .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                .accessibilityIdentifier("giftCardsAddEmptyIcon")

            Text(.GiftCards.giftCardsAddEmptyMessage)
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                .multilineTextAlignment(.center)
                .accessibilityIdentifier("giftCardsAddEmptyMessage")

            PrimaryButton(.GiftCards.giftCardsAddButton, type: .small) {
                handleAddGiftCardAction()
            }
            .trackInteractionAnalytics(for: .onTap) {
                LoyaltyAnalytics.GiftCardHomepage.addCardButtonCTA
            }
            .accessibilityIdentifier("giftCardsAddButton")
        }
        .giftCardsDashedSectionStyle(colorTheme: colorTheme)
        .accessibilityIdentifier("giftCardsAddEmptySection")
    }

    private var buyGiftCardSection: some View {
        Button {
            openBuyGiftCardsLink()
        } label: {
            StandardCard(cardType: .type1) {
                HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                    buyGiftCardImage
                        .layoutPriority(0)

                    VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                        Text(.GiftCards.giftCardsBuyTitle)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .multilineTextAlignment(.leading)
                            .fixedSize(horizontal: false, vertical: true)
                            .accessibilityIdentifier("giftCardsBuyTitle")

                        Text(.GiftCards.giftCardsBuyDescription)
                            .textStyle(.bodySmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .multilineTextAlignment(.leading)
                            .fixedSize(horizontal: false, vertical: true)
                            .accessibilityIdentifier("giftCardsBuyDescription")
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .layoutPriority(1)
                }
                .padding(.trailing, SpaceToken.spaceLarge.size)
            }
        }
        .buttonStyle(.plain)
        .trackInteractionAnalytics(for: .onTap) {
            LoyaltyAnalytics.GiftCardHomepage.purchaseCardCTA
        }
        .accessibilityIdentifier("giftCardsBuySection")
    }

    private var buyGiftCardImage: some View {
        Image(icon: .loyalty(type: .gift_card_image_asset))
            .renderingMode(.original)
            .resizable()
            .scaledToFit()
            .frame(width: 104)
            .accessibilityIdentifier("giftCardsBuyImage")
    }

    private func presentSuccessSheetIfNeeded() {
        guard let giftCard = pendingSuccessGiftCard else { return }
        pendingSuccessGiftCard = nil
        addedGiftCardForSuccess = giftCard
    }

    private func handleAddGiftCardAction() {
        if hasEmail {
            showAddGiftCardSheet = true
        } else {
            loyaltyEnvironment.navigateToEditProfileScreenFromGiftCard()
        }
    }

    private func openBuyGiftCardsLink() {
        guard let urlString = appConfig.link(for: .marriottGiftCardBrowsingUrl),
              let url = URL(string: urlString) else {
            return
        }
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
}

private extension View {
    func giftCardsDashedSectionStyle(colorTheme: Theme) -> some View {
        frame(maxWidth: .infinity)
            .padding(SpaceToken.spaceXLarge.size)
            .background(colorTheme.backgroundColor.cardBackground.colorValue)
            .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
            .overlay {
                RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
                    .strokeBorder(
                        colorTheme.borderColor.borderDefault.colorValue,
                        style: StrokeStyle(lineWidth: 1, dash: [4, 4])
                    )
            }
    }
}

#Preview("Gift Cards - Email Required", traits: .loyalty, .chinese) {
    GiftCardsScreen()
}
