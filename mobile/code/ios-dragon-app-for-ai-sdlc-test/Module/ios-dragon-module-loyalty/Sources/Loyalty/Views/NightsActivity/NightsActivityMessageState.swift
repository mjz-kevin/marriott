//
//  NightsActivityMessageState.swift
//  Loyalty
//

import Foundation
import Common

// MARK: - Presentation

enum NightsActivityMessagePresentation: Equatable {
    case none
    case annualProcessing(effectiveYear: String)
    case standard(StandardMessages)

    struct StandardMessages: Equatable {
        var eliteCongratulationsTierName: String?
        var renewStatus: RenewStatus
        var benefitsTarget: LoyaltyTier
    }

    enum RenewStatus: Equatable {
        case renewing(isAmbassadorOrTitanium: Bool, nightsToRenew: Int, remainingRevenue: Int, tierName: String)
        case unlockMore(
            isAmbassadorOrTitanium: Bool,
            nightsToAchieve: Int,
            remainingRevenue: Int,
            nextTierDescription: String,
            singleNight: Bool
        )
        case achieved(isAmbassadorOrTitanium: Bool, tierName: String)
    }
}

// MARK: - Resolver Input

struct NightsActivityRewardsContext: Equatable, Sendable {
    let achieveLevelReasonCode: String?
    let isLifetime: Bool
    let isRenewingCurrentLevel: Bool
    let remainingRevenue: Int
    let eliteNightsToAchieve: Int
    let eliteNightsToRenewCurrent: Int
    let nextLevelTypeDescription: String?
}

struct NightsActivityAnnualProcessingConfig: Equatable, Sendable {
    let featureEnabled: Bool
    let messagingDate: String
    let effectiveYear: String
}

struct NightsActivityMessageResolution: Equatable {
    let presentation: NightsActivityMessagePresentation
    let updatedMemberLevel: String
}

// MARK: - Resolver

enum NightsActivityMessageResolver {
    static let downgradeCodes: Set<String> = ["DN", "R1", "D2", "DG", "ID", "R5"]

    static func shouldShowAnnualProcessing(
        config: NightsActivityAnnualProcessingConfig,
        now: Date = Date()
    ) -> Bool {
        guard config.featureEnabled else { return false }

        guard let messagingDate = config.messagingDate.nilIfBlank(),
              let effectiveYear = config.effectiveYear.nilIfBlank() else { return false }
        guard let thresholdDate = DateFormatter.date(string: messagingDate, format: .custom("MM/dd/yyyy")) else {
            return false
        }
        return now >= thresholdDate
    }

    static func resolve(
        currentTier: LoyaltyTier?,
        rewards: NightsActivityRewardsContext?,
        storedMemberLevel: String,
        annualProcessing: NightsActivityAnnualProcessingConfig,
        now: Date = Date()
    ) -> NightsActivityMessageResolution {
        if shouldShowAnnualProcessing(config: annualProcessing, now: now) {
            return NightsActivityMessageResolution(
                presentation: .annualProcessing(
                    effectiveYear: annualProcessing.effectiveYear.trimmingCharacters(in: .whitespacesAndNewlines)
                ),
                updatedMemberLevel: storedMemberLevel
            )
        }

        guard let currentTier, let rewards else {
            return NightsActivityMessageResolution(presentation: .none, updatedMemberLevel: storedMemberLevel)
        }

        let currentLevelName = currentTier.localizedName.toString()
        var eliteCongratulationsTierName: String?
        var updatedMemberLevel = storedMemberLevel

        if storedMemberLevel != currentTier.name {
            let isDowngraded = downgradeCodes.contains(rewards.achieveLevelReasonCode ?? "")

            if currentLevelName != storedMemberLevel, !isDowngraded, !rewards.isLifetime {
                eliteCongratulationsTierName = currentLevelName
            }

            updatedMemberLevel = currentTier.name
        }

        let notAchievedNextLevel = currentTier != .ambassador
            && (rewards.remainingRevenue > 0 || rewards.eliteNightsToAchieve > 0)
        let isAmbassadorOrTitanium = currentTier == .ambassador
            || (currentTier == .titanium && rewards.eliteNightsToRenewCurrent == 0)

        let renewStatus: NightsActivityMessagePresentation.RenewStatus
        if rewards.isRenewingCurrentLevel {
            renewStatus = .renewing(
                isAmbassadorOrTitanium: isAmbassadorOrTitanium,
                nightsToRenew: rewards.eliteNightsToRenewCurrent,
                remainingRevenue: rewards.remainingRevenue,
                tierName: currentLevelName
            )
        } else if notAchievedNextLevel {
            var nextTierDescription = rewards.nextLevelTypeDescription ?? ""
            if !nextTierDescription.containsChineseCharacters {
                nextTierDescription = currentTier.nextLoyaltyTier.localizedName.toString()
            }
            renewStatus = .unlockMore(
                isAmbassadorOrTitanium: isAmbassadorOrTitanium,
                nightsToAchieve: rewards.eliteNightsToAchieve,
                remainingRevenue: rewards.remainingRevenue,
                nextTierDescription: nextTierDescription,
                singleNight: rewards.eliteNightsToAchieve == 1
            )
        } else {
            renewStatus = .achieved(
                isAmbassadorOrTitanium: isAmbassadorOrTitanium,
                tierName: currentLevelName
            )
        }

        let nextLevel = min(LoyaltyTier.ambassador.rawValue, currentTier.rawValue + 1)
        let benefitsTarget = LoyaltyTier(rawValue: nextLevel) ?? currentTier.nextLoyaltyTier

        return NightsActivityMessageResolution(
            presentation: .standard(
                .init(
                    eliteCongratulationsTierName: eliteCongratulationsTierName,
                    renewStatus: renewStatus,
                    benefitsTarget: benefitsTarget
                )
            ),
            updatedMemberLevel: updatedMemberLevel
        )
    }
}
