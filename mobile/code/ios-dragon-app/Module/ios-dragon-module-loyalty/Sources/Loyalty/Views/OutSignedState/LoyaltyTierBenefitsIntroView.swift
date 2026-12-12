//
//  LoyaltyTierBenefitsIntroView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/9/24.
//
import SwiftUI
import CommonUI
import CommonData

struct LoyaltyTierIntroView: View {
    @Environment(\.analytics) var analytics
    
    @Binding var navigationControl: BonvoyNavigationControl
    
    var tier: LoyaltyTier = .member
    
    let loyaltyBenefits = LoyaltyBenefits()
    var currentBenefits: [Benefit] {
        loyaltyBenefits.outSignedStateBenefits(for: tier)
    }
    var benefitSubtitle: LocalizedStringResource {
        switch tier {
        case .member:
            LocalizedStringResource.LoggedOut.loggedoutBenefitMemeberSubtitleMessage
        case .silver, .gold, .platinum, .titanium:
            LocalizedStringResource.LoggedOut.loggedoutBenefitsNightsRequiredMessage(tier.nightsRequired)
        case .ambassador:
            LocalizedStringResource.LoggedOut.loggedoutBenefitsAmbassdorNightsRequiredMessage
        }
    }
    
    var headerView: some View {
        HStack(alignment: .center, spacing: .space.large) {
            VStack(alignment: .leading, spacing: .space.small) {
                Text(tier.localizedName)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("tierName")
                Text(benefitSubtitle)
                    .textStyle(.labelSmall)
                    .accessibilityIdentifier("tierMessage")
            }
            Spacer()
            Image(icon: .loyalty(type: .elite_status))
                .accessibilityIdentifier("achievedIcon")
        }
        .foregroundStyle(.theme.text.defaultInverse)
        .padding(.all, .space.large)
        .background(tier.bannerGradient())
    }
    
    var benefitView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            ForEach(currentBenefits.indices, id: \.self) { index in
                HStack(alignment: .center) {
                    Image(icon: currentBenefits[index].icon)
                        .resizable()
                        .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                        .foregroundStyle(tier.highlightColor())
                        .accessibilityHidden(true)
                    Text(currentBenefits[index].shortName ?? currentBenefits[index].name)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("benefitName")
                    Spacer()
                    if index == 0 {
                        TertiaryButtonNavigation(
                            .LoggedOut.loggedoutBenefitMoreAction,
                            type: .rightIcon(icon: .system(type: .arrow_forward)),
                            customTextColor: tier.highlightColor(),
                            verticalPadding: .space.small,
                            value: AccountRootNavigation.benefits(tier))
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(tier.highlightColor())
                        .trackInteractionAnalytics(for: .onTap, {
                            LoyaltyAnalytics.AccountSignInModal.moreBenefitCTA
                        })
                        .accessibilityIdentifier("benefitMoreCta")
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.all, .space.large)
        .background(tier.highlightColor().opacity(0.1))
    }
        
    var body: some View {
        VStack(alignment: .leading, spacing: .zero) {
            headerView
            benefitView
        }
        .cornerRadius(.borderRadius.cardDefault)
        .onTapGesture {
            analytics.track(event: LoyaltyAnalytics.AccountSignInModal.moreBenefitCTA)
            navigationControl.push(AccountRootNavigation.benefits(tier))
        }
    }
}

struct LoyaltyTierBenefitsIntroView: View {
    @Binding var navigationControl: BonvoyNavigationControl
    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                LoyaltyTierIntroView(navigationControl: $navigationControl, tier: tier)
                    .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: .space.large)
                    .id(tier)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("loyaltyBanner")
            }
        }
        .accessibilityIdentifier("benefitsOutSignedStateView")
    }
}


#Preview {
    @State var navigationControl: BonvoyNavigationControl = .init()
    LoyaltyTierBenefitsIntroView(navigationControl: $navigationControl)
        .appMargin()
}
