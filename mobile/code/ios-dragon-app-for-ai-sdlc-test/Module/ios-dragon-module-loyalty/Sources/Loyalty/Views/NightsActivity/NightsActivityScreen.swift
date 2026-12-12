//
//  NightsActivityScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/18/25.
//

import SwiftUI
import Common
import CommonUI


struct NightsActivityScreen: View {

    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.featureFlags) private var featureFlags
    @Environment(\.mobileConfig) private var mobileConfig
    @Environment(\.appConfig) private var appConfig

    @AppStorage("nightsActivityMemberLevel") private var memberLevel: String = ""
    @State private var messagePresentation: NightsActivityMessagePresentation = .none

    private let messagePresentationOverride: NightsActivityMessagePresentation?
    private var loyaltyInformation: LoyaltyInformation? {
        loyaltyEnvironment.guestInformation?.loyaltyInformation
    }

    init(messagePresentation: NightsActivityMessagePresentation? = nil) {
        self.messagePresentationOverride = messagePresentation
    }

    var body: some View {
        TrackableScrollView(title: .Loyalty.nightsActivityTitle) {
            VStack(alignment: .leading, spacing: 0) {
                if let memberTier = loyaltyEnvironment.currentTier?.localizedName {
                    Text(.Loyalty.nightsActivityWelcome(memberTier.toString()))
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("welcomeMessage")
                }

                NightsActivityMessageContent(
                    presentation: resolvedPresentation,
                    tierTintColor: loyaltyEnvironment.currentTier?.tintColor() ?? colorTheme.iconColor.iconDefault.colorValue,
                    effectiveYear: mobileConfig.nightDetailsBearWithUsMessagingEffectiveYear,
                    onLearnMore: openAnnualProcessingLearnMoreURL
                )

                NightsTotalView(nightsTotals: nightsTotals)
            }
            .appMargin()
        }
        .hideBonvoyTabBar()
        .onAppear {
            refreshMessages()
        }
    }

    private var resolvedPresentation: NightsActivityMessagePresentation {
        messagePresentationOverride ?? messagePresentation
    }

    var nightsTotals: [NightsTotal] {
        loyaltyInformation?.rewardsSummary.map { summary in
            NightsTotal(
                year: summary.year,
                paidNights: summary.paidNights,
                redeemedNights: summary.redemptionNights,
                promotionalNights: summary.promotionNights,
                bonvoyCreditCard: summary.creditCardNights,
                bonvoyEvents: summary.rewardsEventsNights,
                totalQualifiedSpend: summary.totalRevenue
            )
        } ?? []
    }

    private func refreshMessages() {
        guard messagePresentationOverride == nil else { return }

        let rewards = loyaltyInformation?.rewards
        let resolution = NightsActivityMessageResolver.resolve(
            currentTier: loyaltyEnvironment.currentTier,
            rewards: rewards.map(makeRewardsContext),
            storedMemberLevel: memberLevel,
            annualProcessing: annualProcessingConfig
        )

        messagePresentation = resolution.presentation
        memberLevel = resolution.updatedMemberLevel
    }

    @MainActor
    private func makeRewardsContext(from rewards: GuestRewards) -> NightsActivityRewardsContext {
        NightsActivityRewardsContext(
            achieveLevelReasonCode: rewards.achieveLevelReasonCode,
            isLifetime: rewards.loyaltyTierLevelType.isLifetime,
            isRenewingCurrentLevel: rewards.isRenewingCurrentLevel,
            remainingRevenue: rewards.remainingRevenue,
            eliteNightsToAchieve: rewards.eliteNightsToAchieve,
            eliteNightsToRenewCurrent: rewards.eliteNightsToRenewCurrent,
            nextLevelTypeDescription: rewards.nextLevelTypeDescription
        )
    }

    private var annualProcessingConfig: NightsActivityAnnualProcessingConfig {
        NightsActivityAnnualProcessingConfig(
            featureEnabled: featureFlags.mRTBearWithUsMessagingP1Feature,
            messagingDate: mobileConfig.nightDetailsBearWithUsMessagingDate,
            effectiveYear: mobileConfig.nightDetailsBearWithUsMessagingEffectiveYear
        )
    }

    private func openAnnualProcessingLearnMoreURL() {
        guard let link = appConfig.link(for: .nightsDetailBearWithUsMessagingLearnMoreUrl),
              let url = URL(string: link) else { return }
        loyaltyEnvironment.navigateToWrapperWebView(url: url)
    }
}

struct NightsTotal {
    var year: Int = 0
    var paidNights: Int = 0
    var redeemedNights: Int = 0

    var promotionalNights: Int = 0
    var bonvoyCreditCard: Int = 0
    var bonvoyEvents: Int = 0

    var totalQualifiedSpend: Int = 0
    var currency: String = "USD"

    var formattedTotalQualifiedSpend: String {
        let formattedSpend = totalQualifiedSpend.formatted(
            .number
                .grouping(.automatic)
                .locale(Locale(identifier: "zh_CN"))
        )
        return "\(formattedSpend) \(currency)"
    }
    
    var nightsStayedTotal: Int { paidNights + redeemedNights }
    var bonusNightsTotal: Int { promotionalNights + bonvoyCreditCard + bonvoyEvents }
    var totalNights: Int { nightsStayedTotal + bonusNightsTotal }
}

#Preview(traits: .chinese, .loyalty) {
    NavigationStack {
        NightsActivityScreen()
    }
}
