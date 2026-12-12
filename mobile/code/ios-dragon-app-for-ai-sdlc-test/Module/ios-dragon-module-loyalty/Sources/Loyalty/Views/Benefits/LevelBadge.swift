//
//  LevelBadge.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/7/24.
//

import SwiftUI
import CommonUI

struct LevelBadge: View {
    @Environment(\.colorTheme) var colorTheme
    
    let tier: LoyaltyTier
    
    var body: some View {
        HStack {
            badge
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 2) {
                    Text(Localizable.yourLevel)
                        .accessibilityIdentifier("currentLevelLabel")
                }
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(colorTheme.textColor.alternateTextInverse.colorValue)
             
                Text(tier.localizedName)
                    .textStyle(.subtitleMedium)
                    .accessibilityIdentifier("tierLevel")
            }
            Spacer()
            NavigationLink(value: AccountRootNavigation.benefits()) {
                HStack {
                    Text(Localizable.privilegeMessage(for: tier.activeBenefitCount))
                        .multilineTextAlignment(.leading)
                    Image(systemName: "chevron.right")
                        .scaleEffect(0.7)
                }
                .textStyle(.buttonSmall)
                .foregroundStyle(tier.highlightColor())
            }
            .trackInteractionAnalytics(for: .onTap, {
                LoyaltyAnalytics.AccountLanding.memberBenefitsCTA
            })
            .accessibilityIdentifier("priviledgeMessage")
                
        }
    }
    
    var badge: some View {
        TierBadge(tier: tier)
    }
    
    struct Localizable {
        static var yourLevel: LocalizedStringResource {
            .init(
                "loyalty_your_level",
                defaultValue: "Your level",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Your Level - Title"
            )
        }
        
        static func privilegeMessage(for count: Int) -> LocalizedStringResource {
            .init(
               "loyalty_privilege_count_message",
               defaultValue: "You can enjoy \(count)\nexclusive privileges",
               table: "Loyalty",
               bundle: .atURL(Bundle.module.bundleURL),
               comment: "Loyalty - Privilege Count Message"
            )
        }
        
    }
}

struct TierBadge: View {
    @Environment(\.colorTheme) var colorTheme
    var tier: LoyaltyTier
    
    var body: some View {
        ZStack {
            Image("Star", bundle: .module)
                .renderingMode(.template)
                .foregroundStyle(tier.bannerGradient())
                .accessibilityIdentifier("tierBadgeImage")
                .overlay {
                    Image(icon: .loyalty(type: .elite_status))
                        .resizable()
                        .padding(6)
                        .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
                        .accessibilityIdentifier("tierBadge")
                }
        }
    }
}


#Preview("Chinese Level Badges", traits: .chinese) {
    VStack {
        LevelBadge(tier: .member)
        LevelBadge(tier: .silver)
        LevelBadge(tier: .gold)
        LevelBadge(tier: .platinum)
        LevelBadge(tier: .titanium)
        LevelBadge(tier: .ambassador)
    }
    .padding(.all, with: .demiXLarge)
}

#Preview("English Level Badges", traits: .english) {
    VStack {
        LevelBadge(tier: .member)
        LevelBadge(tier: .silver)
        LevelBadge(tier: .gold)
        LevelBadge(tier: .platinum)
        LevelBadge(tier: .titanium)
        LevelBadge(tier: .ambassador)
    }
    .padding(.all, with: .demiXLarge)
}
