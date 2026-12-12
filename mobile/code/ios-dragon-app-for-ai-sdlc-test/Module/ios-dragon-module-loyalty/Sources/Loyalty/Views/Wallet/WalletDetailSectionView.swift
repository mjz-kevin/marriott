//
//  WalletDetailSectionView.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonUI
import CommonData
import MBoxes

struct WalletDetailSectionView: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.analytics) private var analytics

    @State private var displayedAwardStatusTag: WalletAwardStatusTag?

    let cobrandModel: CobrandModel?
    let onCobrandLinkOpen: (URL) -> Void

    private var giftCardWalletSummary: GiftCardWalletSummary {
        loyaltyEnvironment.giftCardWalletSummary
    }

    private var rewardsCount: Int {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.awardsCount ?? 0
    }

    private var expiringAwardsCount: Int {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.expiringAwardsCount ?? 0
    }

    private var paymentMethodsCount: Int {
        loyaltyEnvironment.paymentMethods?.count ?? 0
    }

    private var expiringPaymentMethodsCount: Int {
        loyaltyEnvironment.paymentMethods?
            .compactMap { $0.toPaymentMethodInfo() }
            .expiringSoonCount ?? 0
    }
    
    private var statusTag: GiftCardStatusTag? {
        if loyaltyEnvironment.hasNewGiftCards {
            return .new
        }
        let expiringSoonCount = giftCardWalletSummary.expiringSoonCount
        if expiringSoonCount > 0 {
            return .expiringSoon(count: expiringSoonCount)
        }
        return nil
    }

    var body: some View {
        VStack(spacing: 0) {
            walletDetailMenuSection

            if let cobrandModel {
                CreditCardSmallView(
                    imageURL: cobrandModel.imageURL,
                    headlineTitle: cobrandModel.headlineText ?? "",
                    caption: cobrandModel.bodyText,
                    vertical: true
                ) {
                    if let destination = cobrandModel.destinationURL.flatMap(URL.init(string:)) {
                        onCobrandLinkOpen(destination)
                        analytics.track(event:
                            LoyaltyAnalytics.Content.merchandising(
                                pageName: LoyaltyAnalytics.WalletDetail.screenViewed.pageName,
                                lane: Mbox.Name.CNAPP_AccountLoyaltyCoBrand.rawValue,
                                tracking: .init(analyticsName: cobrandModel.analyticsName, analyticsCategory: nil, metaTags: nil),
                                position: 1,
                                type: .click))
                    }
                }
                .tint(loyaltyEnvironment.currentTier?.tintColor())
                .padding(.horizontal, SpaceToken.spaceXLarge.size)
                .padding(.top, SpaceToken.spaceLarge.size)
                .accessibilityIdentifier("creditCardSmallView")
            }
        }
    }

    private var walletDetailMenuSection: some View {
        VStack(spacing: 0) {
            walletDetailSectionDivider
            walletDetailMenuRows
        }
    }

    private var walletDetailSectionDivider: some View {
        colorTheme.backgroundColor.baseBackground.colorValue
            .frame(height: SpaceToken.spaceDemiLarge.size)
            .frame(maxWidth: .infinity)
            .ignoresSafeArea(edges: .horizontal)
            .accessibilityIdentifier("walletDetailSectionDivider")
    }

    private var walletDetailMenuRows: some View {
        VStack(spacing: 0) {
            NavigationLink(value: AccountRootNavigation.rewards) {
                WalletDetailMenuRow(
                    icon: .loyalty(type: .free_night_award),
                    title: .Loyalty.walletHubRewardsLabel,
                    subtitle: {
                        walletAwardCountSubtitle(statusTag: displayedAwardStatusTag)
                    }
                )
            }
            .buttonStyle(.plain)
            .trackInteractionAnalytics(for: .onTap, {
                LoyaltyAnalytics.WalletDetail.awardsCTA
            })
            .accessibilityIdentifier("walletDetailRewardsRow")

            
            HorizontalDivider()
            NavigationLink(value: AccountRootNavigation.giftCards(true)) {
                WalletDetailMenuRow(
                    icon: .hospitality(type: .gift),
                    title: .Loyalty.walletHubGiftCardsLabel,
                    subtitle: {
                        giftCardsCountSubtitle(summary: giftCardWalletSummary)
                    }
                )
            }
            .buttonStyle(.plain)
            .accessibilityIdentifier("walletDetailGiftCardsRow")
            
            HorizontalDivider()
            
            NavigationLink(value: PaymentMethodDestinations.listMethods) {
                WalletDetailMenuRow(
                    icon: .system(type: .key_station),
                    title: .Settings.paymentMethodTitle,
                    subtitle: {
                        walletCountSubtitle(
                            countText: .Loyalty.walletDetailCountPaymentSaved(paymentMethodsCount),
                            expiringCount: expiringPaymentMethodsCount,
                            expiringText: .Loyalty.walletDetailExpiringPayment(expiringPaymentMethodsCount)
                        )
                    }
                )
            }
            .buttonStyle(.plain)
            .trackInteractionAnalytics(for: .onTap, {
                LoyaltyAnalytics.WalletDetail.paymentMethodsCTA
            })
            .accessibilityIdentifier("walletDetailPaymentMethodsRow")

            HorizontalDivider()

            NavigationLink(value: AccountRootNavigation.accountActivity) {
                WalletDetailMenuRow(
                    icon: .loyalty(type: .wallet_activity),
                    title: .Activity.accountActivityTitle,
                    subtitle: {
                        Text(.Loyalty.walletDetailAccountActivitySubtitle)
                            .textStyle(.bodySmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    }
                )
            }
            .buttonStyle(.plain)
            .trackInteractionAnalytics(for: .onTap, {
                LoyaltyAnalytics.WalletDetail.accountActivityCTA
            })
            .accessibilityIdentifier("walletDetailAccountActivityRow")
        }
        .padding(.horizontal, SpaceToken.spaceXLarge.size)
        .onAppear {
            captureAwardStatusTagForCurrentVisit()
        }
        .task {
            try? await loyaltyEnvironment.refreshPaymentMethods()
        }
    }

    @ViewBuilder
    private func giftCardsCountSubtitle(summary: GiftCardWalletSummary) -> some View {
        HStack(spacing: 0) {
            Text(.Loyalty.walletDetailCountGiftCards(summary.totalCount))
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)

            if let statusTag {
                Text(.Loyalty.walletDetailSubtitleSeparator)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)

                Text(statusTag.giftCardsDetailSubtitleText)
                    .textStyle(.bodySmall)
                    .foregroundStyle(detailSubtitleColor(for: statusTag))
            }
        }
    }

    private func detailSubtitleColor(for status: GiftCardStatusTag) -> Color {
        switch status {
        case .new:
            colorTheme.textColor.successText.colorValue
        case .expiringSoon:
            colorTheme.textColor.attentionText.colorValue
        }
    }

    @ViewBuilder
    private func walletAwardCountSubtitle(statusTag: WalletAwardStatusTag?) -> some View {
        HStack(spacing: 0) {
            Text(.Loyalty.walletDetailCountRewards(rewardsCount))
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)

            if let statusTag {
                Text(.Loyalty.walletDetailSubtitleSeparator)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)

                switch statusTag {
                case .new:
                    Text(.Loyalty.walletHubNewAwardsTag)
                        .textStyle(.bodySmall)
                        .foregroundStyle(colorTheme.textColor.successText.colorValue)
                        .accessibilityIdentifier("walletDetailRewards\(statusTag.accessibilitySuffix)")
                case .expiringSoon:
                    Text(.Loyalty.walletDetailExpiringRewards(expiringAwardsCount))
                        .textStyle(.bodySmall)
                        .foregroundStyle(colorTheme.textColor.attentionText.colorValue)
                        .accessibilityIdentifier("walletDetailRewards\(statusTag.accessibilitySuffix)")
                }
            }
        }
    }

    @ViewBuilder
    private func walletCountSubtitle(
        countText: LocalizedStringResource,
        expiringCount: Int,
        expiringText: LocalizedStringResource
    ) -> some View {
        HStack(spacing: 0) {
            Text(countText)
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
            if expiringCount > 0 {
                Text(.Loyalty.walletDetailSubtitleSeparator)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                Text(expiringText)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.attentionText.colorValue)
            }
        }
    }

    private func captureAwardStatusTagForCurrentVisit() {
        displayedAwardStatusTag = loyaltyEnvironment.walletAwardStatusTag
    }

}

// MARK: - Wallet detail menu row

private struct WalletDetailMenuRow<Subtitle: View>: View {
    @Environment(\.colorTheme) private var colorTheme

    let icon: Icon
    let title: LocalizedStringResource
    @ViewBuilder var subtitle: () -> Subtitle

    var body: some View {
        HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
            HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                Image(icon: icon)
                    .renderingMode(.template)
                    .resizable()
                    .scaledToFit()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                    .accessibilityIdentifier("walletDetailRowIcon")

                VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                    Text(title)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .accessibilityIdentifier("walletDetailRowTitle")

                    subtitle()
                        .accessibilityIdentifier("walletDetailRowSubtitle")
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            Image(icon: .system(type: .arrow_right))
                .resizable()
                .frame(width: 24, height: 24)
                .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                .accessibilityIdentifier("walletDetailRowChevron")
        }
        .padding(.vertical, SpaceToken.spaceLarge.size)
        .contentShape(Rectangle())
    }
}

#Preview("Wallet Detail - Awards New", traits: .chinese) {
    WalletDetailSectionPreview(
        awards: [
            .init(type: .freeNightAward, name: "Free Night Award", expires: Date().adding(.day, value: 30), count: 3)
        ],
        previousFreeNightAwardsCount: 0
    )
}

#Preview("Wallet Detail - Awards Expiring", traits: .chinese) {
    WalletDetailSectionPreview(
        awards: [
            .init(type: .freeNightAward, name: "Free Night Award", expires: Date().adding(.day, value: 30), count: 3)
        ],
        previousFreeNightAwardsCount: 1
    )
}

#Preview("Wallet Detail - Awards Default", traits: .chinese) {
    WalletDetailSectionPreview(
        awards: [
            .init(type: .freeNightAward, name: "Free Night Award", expires: Date().adding(.day, value: 90), count: 3)
        ],
        previousFreeNightAwardsCount: 1
    )
}

@MainActor
private struct WalletDetailSectionPreview: View {
    private let environment: LoyaltyEnvironment

    init(awards: [GuestAward], previousFreeNightAwardsCount: Int) {
        let previewEnvironment = LoyaltyEnvironment.previewEnvironment()
        let altCustomerId = "wallet-detail-section-preview-\(previousFreeNightAwardsCount)-\(awards.first?.expires.timeIntervalSince1970 ?? 0)"
        let guestInformation = GuestInformation.sample.withAwards(awards, altCustomerId: altCustomerId)

        previewEnvironment.setLoginState(.authenticated(customerId: "wallet-detail-section-preview", altCustomerId: altCustomerId))
        previewEnvironment.setLoginState(.loggedIn(guest: guestInformation))
        previewEnvironment.previousFreeNightAwardsCount = previousFreeNightAwardsCount
        previewEnvironment.previousNightlyUpgradeAwardsCount = 0

        self.environment = previewEnvironment
    }

    var body: some View {
        WalletDetailSectionView(cobrandModel: nil, onCobrandLinkOpen: { _ in })
            .environment(environment)
            .snackbarContainer()
    }
}

private extension GuestInformation {
    func withAwards(_ awards: [GuestAward], altCustomerId: String) -> GuestInformation {
        var loyaltyInformation = loyaltyInformation
        loyaltyInformation.awards = awards

        return GuestInformation(
            altCustomerId: altCustomerId,
            loyaltyInformation: loyaltyInformation,
            guestProfile: guestProfile,
            contactInformation: contactInformation,
            subscriptions: subscriptions,
            communicationOptions: communicationOptions
        )
    }
}
