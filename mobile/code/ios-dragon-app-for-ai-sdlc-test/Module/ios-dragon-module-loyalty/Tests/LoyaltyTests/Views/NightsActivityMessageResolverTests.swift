//
//  NightsActivityMessageResolverTests.swift
//  LoyaltyTests
//

import Foundation
import Testing
@testable import Loyalty
import Common

@Suite("NightsActivityMessageResolver")
struct NightsActivityMessageResolverTests {
    private let annualProcessingDate = "01/02/2025"
    private let annualProcessingYear = "2026"
    private let afterThreshold = Date(timeIntervalSince1970: 1_767_225_600) // 2026-01-01
    private let beforeThreshold = Date(timeIntervalSince1970: 1_735_689_600) // 2025-01-01

    private var enabledAnnualProcessing: NightsActivityAnnualProcessingConfig {
        .init(
            featureEnabled: true,
            messagingDate: annualProcessingDate,
            effectiveYear: annualProcessingYear
        )
    }

    @Test("Shows annual processing when feature flag and date threshold are met")
    func showsAnnualProcessingMessage() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(),
            storedMemberLevel: LoyaltyTier.gold.name,
            annualProcessing: enabledAnnualProcessing,
            now: afterThreshold
        )

        #expect(result.presentation == .annualProcessing(effectiveYear: annualProcessingYear))
        #expect(result.updatedMemberLevel == LoyaltyTier.gold.name)
    }

    @Test("Annual processing suppresses standard renew messaging")
    func annualProcessingSuppressesStandardMessages() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(isRenewingCurrentLevel: true),
            storedMemberLevel: LoyaltyTier.member.name,
            annualProcessing: enabledAnnualProcessing,
            now: afterThreshold
        )

        #expect(result.presentation == .annualProcessing(effectiveYear: annualProcessingYear))
    }

    @Test("Does not show annual processing before threshold date")
    func hidesAnnualProcessingBeforeThreshold() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(),
            storedMemberLevel: LoyaltyTier.gold.name,
            annualProcessing: enabledAnnualProcessing,
            now: beforeThreshold
        )

        guard case .standard = result.presentation else {
            Issue.record("Expected standard messaging before threshold date")
            return
        }
    }

    @Test("Shows elite congratulations when tier changes and member is not downgraded")
    func showsEliteCongratulationsOnTierChange() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(achieveLevelReasonCode: "UP"),
            storedMemberLevel: LoyaltyTier.silver.name,
            annualProcessing: disabledAnnualProcessing,
            now: afterThreshold
        )

        guard case let .standard(messages) = result.presentation else {
            Issue.record("Expected standard messaging")
            return
        }

        #expect(messages.eliteCongratulationsTierName != nil)
        #expect(result.updatedMemberLevel == LoyaltyTier.gold.name)
    }

    @Test("Hides elite congratulations for downgrade reason codes")
    func hidesEliteCongratulationsForDowngrade() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(achieveLevelReasonCode: "DN"),
            storedMemberLevel: LoyaltyTier.silver.name,
            annualProcessing: disabledAnnualProcessing,
            now: afterThreshold
        )

        guard case let .standard(messages) = result.presentation else {
            Issue.record("Expected standard messaging")
            return
        }

        #expect(messages.eliteCongratulationsTierName == nil)
        #expect(result.updatedMemberLevel == LoyaltyTier.gold.name)
    }

    @Test("Uses renewing status when member is renewing current level")
    func usesRenewingStatus() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(isRenewingCurrentLevel: true, eliteNightsToRenewCurrent: 5),
            storedMemberLevel: LoyaltyTier.gold.name,
            annualProcessing: disabledAnnualProcessing,
            now: afterThreshold
        )

        guard case let .standard(messages) = result.presentation else {
            Issue.record("Expected standard messaging")
            return
        }

        #expect(
            messages.renewStatus == .renewing(
                isAmbassadorOrTitanium: false,
                nightsToRenew: 5,
                remainingRevenue: 0,
                tierName: LoyaltyTier.gold.localizedName.toString()
            )
        )
    }

    @Test("Uses unlock-more status when next level is not achieved")
    func usesUnlockMoreStatus() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .gold,
            rewards: makeRewardsContext(
                isRenewingCurrentLevel: false,
                eliteNightsToAchieve: 8,
                remainingRevenue: 3_000,
                nextLevelTypeDescription: "Platinum"
            ),
            storedMemberLevel: LoyaltyTier.gold.name,
            annualProcessing: disabledAnnualProcessing,
            now: afterThreshold
        )

        guard case let .standard(messages) = result.presentation else {
            Issue.record("Expected standard messaging")
            return
        }

        #expect(
            messages.renewStatus == .unlockMore(
                isAmbassadorOrTitanium: false,
                nightsToAchieve: 8,
                remainingRevenue: 3_000,
                nextTierDescription: LoyaltyTier.platinum.localizedName.toString(),
                singleNight: false
            )
        )
    }

    @Test("Uses achieved status when member has met next-level requirements")
    func usesAchievedStatus() {
        let result = NightsActivityMessageResolver.resolve(
            currentTier: .platinum,
            rewards: makeRewardsContext(
                isRenewingCurrentLevel: false,
                eliteNightsToAchieve: 0,
                remainingRevenue: 0
            ),
            storedMemberLevel: LoyaltyTier.platinum.name,
            annualProcessing: disabledAnnualProcessing,
            now: afterThreshold
        )

        guard case let .standard(messages) = result.presentation else {
            Issue.record("Expected standard messaging")
            return
        }

        #expect(
            messages.renewStatus == .achieved(
                isAmbassadorOrTitanium: false,
                tierName: LoyaltyTier.platinum.localizedName.toString()
            )
        )
    }

    private var disabledAnnualProcessing: NightsActivityAnnualProcessingConfig {
        .init(featureEnabled: false, messagingDate: annualProcessingDate, effectiveYear: annualProcessingYear)
    }

    private func makeRewardsContext(
        achieveLevelReasonCode: String? = "UP",
        isLifetime: Bool = false,
        isRenewingCurrentLevel: Bool = false,
        remainingRevenue: Int = 0,
        eliteNightsToAchieve: Int = 0,
        eliteNightsToRenewCurrent: Int = 0,
        nextLevelTypeDescription: String? = nil
    ) -> NightsActivityRewardsContext {
        NightsActivityRewardsContext(
            achieveLevelReasonCode: achieveLevelReasonCode,
            isLifetime: isLifetime,
            isRenewingCurrentLevel: isRenewingCurrentLevel,
            remainingRevenue: remainingRevenue,
            eliteNightsToAchieve: eliteNightsToAchieve,
            eliteNightsToRenewCurrent: eliteNightsToRenewCurrent,
            nextLevelTypeDescription: nextLevelTypeDescription
        )
    }
}
