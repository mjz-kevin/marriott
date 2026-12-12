//
//  RewardsNoneActiveView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import CommonUI

struct RewardsNoneActiveView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.appConfig) var appConfig
    
    var creditURL: String? {
        appConfig.link(for: .creditCardsUrl)
    }
    
    var isCoBrandUser: Bool
    
    var body: some View {
        StandardCard(cardType: .type3) {
            StandardCard(cardType: .type8) {
                VStack(alignment: .center, space: .spaceLarge) {
                    Image.icon(.loyalty(type: .free_night_award))
                        .accessibilityIdentifier("freeNightAwardImage")
                    
                    VStack(alignment: .center, space: .spaceMedium) {
                        Text(RewardsNoneActiveLocalizable.noneActiveTitle)
                            .textStyle(.subtitleMedium)
                            .accessibilityIdentifier("nonActiveTitle")
                        Text(message)
                            .textStyle(.bodySmall)
                            .multilineTextAlignment(.center)
                            .accessibilityIdentifier("nonActiveMessage")
                        
                    }
                    NavigationLink(value: WebNav.externalWebView(url: creditURL ?? "")) {
                        Text(cta)
                    }
                    .buttonStyle(PrimaryButtonStyleImpl(type: .small))
                    .accessibilityIdentifier("nonActiveCTA")
                }
                .padding(.top, with: .demiXLarge)
                .padding([.bottom, .horizontal], with: .spaceLarge)
            }
            .safeAreaPadding(.vertical, SpaceToken.spaceXLarge.size)
            .appMargin()
        }
        .background { colorTheme.backgroundColor.contentBackground.colorValue }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("rewardNoneActiveView")
    }
    
    var message: LocalizedStringResource {
        if isCoBrandUser {
            RewardsNoneActiveLocalizable.coBrandUserMessage
        } else {
            RewardsNoneActiveLocalizable.nonCoBrandUserMessage
        }
    }
    
    var cta: LocalizedStringResource {
        if isCoBrandUser {
            RewardsNoneActiveLocalizable.coBrandUserCTALabel
        } else {
            RewardsNoneActiveLocalizable.nonCoBrandUserCTALabel
        }
    }
}

extension RewardsNoneActiveView {
    
    struct RewardsNoneActiveLocalizable {
        
        static var noneActiveTitle: LocalizedStringResource {
            .init(
                "rewards_none_active_title",
                defaultValue: "No Active Rewards",
                table: "Rewards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Rewards None Active title text"
            )
        }
        
        static var coBrandUserMessage: LocalizedStringResource {
            .init(
                "rewards_none_active_co_brand_message",
                defaultValue: "Unlock rewards through your Annual Choice Benefit after reaching 75 Elite Night Credits. Explore our promotions and offers.",
                table: "Rewards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Rewards None Active Co Brand User message"
            )
        }
        
        static var nonCoBrandUserMessage: LocalizedStringResource {
            .init(
                "rewards_none_active_non_co_brand_message",
                defaultValue: "Unlock rewards through your Annual Choice Benefit after reaching 50 and 75 Elite Night Credits, or through a Marriott Bonvoy® Credit Card.",
                table: "Rewards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Rewards None Active Non-Co Brand User message"
            )
        }
        
        static var coBrandUserCTALabel: LocalizedStringResource {
            .init(
                "rewards_none_active_co_brand_cta",
                defaultValue: "View Promotions & Offers",
                table: "Rewards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Rewards None Active Co Brand User CTA Label"
            )
        }
        
        static var nonCoBrandUserCTALabel: LocalizedStringResource {
            .init(
                "rewards_none_active_non_co_brand_cta",
                defaultValue: "Learn More",
                table: "Rewards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Rewards None Active Non-Co Brand User CTA Label"
            )
        }
    }
}

#Preview(traits: .english) {
    NavigationStack {
        VStack {
            RewardsNoneActiveView(isCoBrandUser: true)
            RewardsNoneActiveView(isCoBrandUser: false)
        }
    }
}

#Preview(traits: .chinese) {
    NavigationStack {
        VStack {
            RewardsNoneActiveView(isCoBrandUser: true)
            RewardsNoneActiveView(isCoBrandUser: false)
        }
    }
}
