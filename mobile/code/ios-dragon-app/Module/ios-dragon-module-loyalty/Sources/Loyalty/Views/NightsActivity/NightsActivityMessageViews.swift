//
//  NightsActivityMessageViews.swift
//  Loyalty
//

import SwiftUI
import CommonUI

// MARK: - Message Router

struct NightsActivityMessageContent: View {
    let presentation: NightsActivityMessagePresentation
    let tierTintColor: Color
    let effectiveYear: String
    let onLearnMore: () -> Void

    var body: some View {
        switch presentation {
        case .none:
            EmptyView()
        case .annualProcessing:
            NightsActivityAnnualProcessingMessageView(
                effectiveYear: effectiveYear,
                onLearnMore: onLearnMore
            )
            .padding(.vertical, with: .spaceLarge)
        case .standard(let messages):
            NightsActivityStandardMessagesView(
                messages: messages,
                tierTintColor: tierTintColor
            )
        }
    }
}

// MARK: - Annual Processing

struct NightsActivityAnnualProcessingMessageView: View {
    @Environment(\.colorTheme) private var colorTheme

    let effectiveYear: String
    let onLearnMore: () -> Void

    var body: some View {
        HStack(alignment: .top, space: .spaceDemiLarge) {
            Image.icon(.loyalty(type: .suite_night_awards), size: .custom(size: CGSize(width: 20, height: 20)))
                .foregroundStyle(.theme.icon.default)
                .padding(.top, .space.small)
                .accessibilityIdentifier("annualProcessingIcon")
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.Loyalty.nightsActivityAnnualProcessingTitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("annualProcessingTitle")
                Text(.Loyalty.nightsActivityAnnualProcessingSubtitle(effectiveYear))
                    .textStyle(.bodyExtraSmall)
                    .padding(.top, .space.small)
                    .accessibilityIdentifier("annualProcessingSubtitle")
                TertiaryButton(
                    .Loyalty.nightsActivityAnnualProcessingViewDetails,
                    type: .rightIcon(icon: .system(type: .arrow_forward)),
                    action: onLearnMore
                )
                .padding(.top, 0)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("annualProcessingLearnMoreButton")
            }
            .foregroundStyle(.theme.text.default)
            .padding(.top, with: .spaceSmall)
        }
        .padding([.horizontal, .top], .space.large)
        .padding(.bottom, .space.medium)
        .overlay {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
                .strokeBorder(colorTheme.borderColor.borderDefault.colorValue, lineWidth: 1)
        }
        .accessibilityIdentifier("annualProcessingMessage")
    }
}

// MARK: - Standard Messages

struct NightsActivityStandardMessagesView: View {
    let messages: NightsActivityMessagePresentation.StandardMessages
    let tierTintColor: Color

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let tierName = messages.eliteCongratulationsTierName {
                NightsActivityEliteCongratulationsView(
                    tierName: tierName,
                    tierTintColor: tierTintColor
                )
                .padding(.top, .space.xLarge)

                HorizontalDivider()
            }

            NightsActivityRenewStatusView(
                renewStatus: messages.renewStatus,
                benefitsTarget: messages.benefitsTarget,
                tierTintColor: tierTintColor
            )
            .padding(.vertical, with: .spaceLarge)
        }
    }
}

struct NightsActivityEliteCongratulationsView: View {
    let tierName: String
    let tierTintColor: Color

    var body: some View {
        HStack(alignment: .top, space: .spaceLarge) {
            Image.icon(.loyalty(type: .promotion_achieved))
                .foregroundStyle(tierTintColor)
                .padding(.top, with: .spaceSmall)
                .accessibilityIdentifier("promotionIcon")
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(.Loyalty.nightsActivityCongratulationsTitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("eliteLevelTitle")
                Text(.Loyalty.nightsActivityCongratulationsDescription(tierName))
                    .textStyle(.bodySmall)
                    .padding(.bottom, with: .spaceLarge)
                    .accessibilityIdentifier("congratulationsMessage")
            }
            .foregroundStyle(.theme.text.default)
        }
    }
}

struct NightsActivityRenewStatusView: View {
    let renewStatus: NightsActivityMessagePresentation.RenewStatus
    let benefitsTarget: LoyaltyTier?
    let tierTintColor: Color

    var body: some View {
        HStack(alignment: .top, space: .spaceLarge) {
            Image.icon(copy(for: renewStatus).icon)
                .padding(.top, with: .spaceSmall)
                .foregroundStyle(tierTintColor)
                .accessibilityIdentifier("renewStatusIcon")
            VStack(alignment: .leading, spacing: 0) {
                Text(copy(for: renewStatus).title)
                    .textStyle(.subtitleMedium)
                    .accessibilityIdentifier("renewStatusTitle")
                if let message = copy(for: renewStatus).message {
                    Text(message)
                        .textStyle(.bodySmall)
                        .padding(.top, with: .spaceSmall)
                        .padding(.bottom, with: .spaceLarge)
                        .accessibilityIdentifier("renewStatusMessage")
                }
                TertiaryButtonNavigation(
                    .Loyalty.nightsActivityRenewStatusPreviewBenefits,
                    type: .rightIcon(icon: .system(type: .arrow_forward)),
                    value: AccountRootNavigation.benefits(benefitsTarget)
                )
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("renewStatusBenefitsButton")
            }
            .foregroundStyle(.theme.text.default)
        }
    }

    private func copy(
        for renewStatus: NightsActivityMessagePresentation.RenewStatus
    ) -> NightsActivityRenewStatusCopy {
        NightsActivityRenewStatusCopy(renewStatus: renewStatus)
    }
}

struct NightsActivityRenewStatusCopy {
    let title: LocalizedStringResource
    let message: LocalizedStringResource?
    let icon: Icon

    init(renewStatus: NightsActivityMessagePresentation.RenewStatus) {
        switch renewStatus {
        case let .renewing(isAmbassadorOrTitanium, nightsToRenew, remainingRevenue, tierName):
            title = .Loyalty.nightsActivityRenewStatusTitleContinue(tierName)
            if isAmbassadorOrTitanium {
                message = .Loyalty.nightsActivityRenewStatusMessageContinueAmbassador(nightsToRenew, remainingRevenue)
            } else {
                message = .Loyalty.nightsActivityRenewStatusMessageContinue(nightsToRenew, tierName)
            }
            icon = .loyalty(type: .renew)
        case let .unlockMore(isAmbassadorOrTitanium, nightsToAchieve, remainingRevenue, nextTierDescription, singleNight):
            title = .Loyalty.nightsActivityRenewStatusTitleUnlockMore
            if isAmbassadorOrTitanium {
                message = .Loyalty.nightsActivityRenewStatusMessageUnlockMoreAmbassador(nightsToAchieve, remainingRevenue)
            } else if singleNight {
                message = .Loyalty.nightsActivityRenewStatusMessageUnlockMoreSingleNight(nextTierDescription)
            } else {
                message = .Loyalty.nightsActivityRenewStatusMessageUnlockMore(nightsToAchieve, nextTierDescription)
            }
            icon = .loyalty(type: .next_level_general)
        case let .achieved(isAmbassadorOrTitanium, tierName):
            title = .Loyalty.nightsActivityCongratulationsTitle
            message = isAmbassadorOrTitanium ? .Loyalty.nightsActivityCongratulationsDescription(tierName) : nil
            icon = .loyalty(type: .promotion_achieved)
        }
    }
}
