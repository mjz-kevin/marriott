//
//  SearchHomeSearchHubViewLoyaltyHeader.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import Common
import CommonData

extension SearchHome.SearchHubView {
    struct LoyaltyHeader: View {
        let loyaltyInfo: SharedLoyaltyInfo
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        
        var body: some View {
            HStack {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(.searchhubGreeting(name: displayName))
                        .textStyle(.labelExtraSmall)
                        .accessibilityIdentifier("greetingText")
                    Text(loyaltyInfo.tierLevel.localizedName)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.defaultInverse.opacity(0.7))
                        .accessibilityIdentifier("tierText")
                }
                Spacer()
                VStack(alignment: .trailing, spacing: .space.small) {
                    HStack(spacing: .space.demiLarge) {
                        HStack(spacing: .space.small) {
                            Image.icon(.system(type: .star_outline), size: .extraSmall, color: .defaultInverse)
                                .accessibilityIdentifier("loyaltyIcon")
                            Text(loyaltyInfo.currentPointsBalance, format: .number)
                                .accessibilityIdentifier("pointsText")
                        }
                        if loyaltyInfo.freeNightAwardsCount > 0 {
                            HStack(spacing: .space.small) {
                                Image.icon(.loyalty(type: .free_night_award), size: .extraSmall, color: .defaultInverse)
                                    .accessibilityIdentifier("loyaltyIcon")
                                Text(loyaltyInfo.freeNightAwardsCount, format: .number)
                                    .accessibilityIdentifier("freeNightText")
                            }
                        }
                    }
                    .fontWeight(.medium)
                    .textStyle(.labelExtraSmall)
                    HStack(spacing: .space.small) {
                        let currentYearNights = loyaltyInfo.currentYearNights ?? 0
                        let nightsToNextTier = loyaltyInfo.tierLevel.nextLoyaltyTier.nightsRequired
                        
                        if loyaltyInfo.tierLevel < .ambassador {
                            Text(.searchhubNightsRequired(nightsThisYear: currentYearNights, nightsRequired: nightsToNextTier))
                                .accessibilityIdentifier("nightsText")
                        } else {
                            Text(.searchhubPremiumNightsRequired(nightsThisYear: currentYearNights))
                                .accessibilityIdentifier("nightsText")
                        }
                        if loyaltyInfo.tierLevel < .ambassador {
                            Text(.searchhubUpgradeTo(tier: String(localized: loyaltyInfo.tierLevel.nextLoyaltyTier.localizedName)))
                                .accessibilityIdentifier("upgradeText")
                        }
                    }
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.defaultInverse.opacity(0.7))
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.vertical, .space.demiLarge)
            .padding(.horizontal, .space.large)
            .background {
                if !(loyaltyInfo.tierLevel == .ambassador || loyaltyInfo.tierLevel == .titanium) {
                    GeometryReader { geometry in
                        loyaltyInfo.tierLevel.bannerGradientView()
                            .frame(width: geometry.size.width, height: geometry.size.height)
                    }
                    .clipped()
                    .edgesIgnoringSafeArea(.all)
                }
            }
            .contentShape(Rectangle())
            .onTapGesture {
                sharedEnvironment.delegate?.navigateToAccount()
            }
            .trackInteractionAnalytics(for: .onTap) {
                SearchAnalytics.SearchHub.loyaltyCTA
            }
        }
        
        // Get formatted name for display
        var displayName: String {
            // Use local names if available for Chinese locale
            if let localGivenName = loyaltyInfo.localGivenName,
               !localGivenName.isEmpty {
                return localGivenName.capitalized
            }
            return loyaltyInfo.givenName.capitalized
        }
    }
}

#Preview {
    SearchHome.SearchHubView.LoyaltyHeader(loyaltyInfo: .mockChinese)
}
