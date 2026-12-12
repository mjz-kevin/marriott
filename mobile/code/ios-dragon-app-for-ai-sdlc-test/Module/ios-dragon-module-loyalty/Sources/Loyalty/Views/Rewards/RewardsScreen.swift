//
//  RewardsScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//

import SwiftUI
import CommonUI
import Common

/// Rewards Screen is different as well.  Let's just create it based on the figma comps.
struct RewardsScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.openURL) var openURL
    @Environment(LoyaltyEnvironment.self) var environment
    
    var tier: LoyaltyTier { environment.currentTier ?? .member }
    @State var showAwardSheetFor: Award? = nil
    
    var hasAwards: Bool {
        !awards(type: .freeNightAward).isEmpty || !awards(type: .nightlyUpgrade).isEmpty
    }
    
    
    var body: some View {
        TrackableScrollView(title: QuickAction.Localizable.quickActionRewards, backgroundTier: tier) {
            VStack {
                StandardCard(cardType: .type3) {
                    VStack {
                        if !hasAwards {
                            RewardsNoneActiveView(isCoBrandUser: environment.loginState.programPartners?.coBrands.isEmpty ?? false)
                        } else {
                            VStack(alignment: .leading, space: .spaceMedium) {
                                
                                if awards(type: .freeNightAward).isEmpty {
                                    rewardsTypeSection(.nightlyUpgrade)
                                    HorizontalDivider()
                                        .padding(.vertical, with: .spaceMedium)
                                    rewardsTypeSection(.freeNightAward)
                                } else {
                                    rewardsTypeSection(.freeNightAward)
                                    HorizontalDivider()
                                        .padding(.vertical, with: .spaceMedium)
                                    rewardsTypeSection(.nightlyUpgrade)
                                }
                                
                            }
                            .safeAreaPadding(SpaceToken.appMargin.size)
                        }
                    }
                    .frame(maxWidth: .infinity)
                }
                
                .background(colorTheme.backgroundColor.contentBackground.colorValue)
                RewardsInfoSummaryView()
            }
            .background(.theme.background.base)
            
            .mainContentBackground()
            .contentMargins(.top, 130)
            .ignoresSafeArea(edges: .bottom)
        }
        .toolbarBackground(tier.backgroundGraident(), for: .navigationBar)
        .sheet(isPresented: Binding(get: {
            showAwardSheetFor != nil
        }, set: { _ in
            showAwardSheetFor = nil
        })) {
            if let award = showAwardSheetFor {
                AwardInfoSheet(info: award) {
                    environment.delegate?.switchToShopSuggestionScreen(useAwards: true)
                }
            }
        }
        .hideBonvoyTabBar()
        .onAppear {
            environment.markAwardsDetailPageViewed()
        }
    }
    
    func awards(type: AwardType) -> [Award] {
        environment.guestInformation?.loyaltyInformation.awards
            .filter { $0.type == type }
            .map { Award(type: $0.type, name: $0.name, expires: $0.expires, count: $0.count) }
            .filter { !$0.isExpired }
            .sorted { lhs, rhs in
                if lhs.isExpiringSoon != rhs.isExpiringSoon {
                    return lhs.isExpiringSoon
                }
                return lhs.expires < rhs.expires
            } ?? []
    }
    
    @ViewBuilder
    func rewardsTypeSection(_ type: AwardType) -> some View {
        let awards = type == .freeNightAward ? awards(type: .freeNightAward) : awards(type: .nightlyUpgrade)
        VStack(alignment: .leading, space: .spaceMedium) {
            HStack(alignment: .center, space: .spaceLarge) {
                Text(title(awardType: type))
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("awardType")
                Text("\(awards.reduce(0) { $0 + $1.count} )")
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.defaultReverse)
                    .background {
                        Circle().foregroundColor(colorTheme.backgroundColor.actionBackground.colorValue)
                            .frame(width: 24, height: 24)
                    }
                    .accessibilityIdentifier("awardCount")
            }
            .padding(.bottom, with: .spaceMedium)
            
            if awards.isEmpty {
                RewardsNoneActiveView(isCoBrandUser: environment.loginState.programPartners?.coBrands.isEmpty ?? false)
            } else {
                ForEach(awards) { award in
                    AwardBanner(award: award, showAwardSheet: Binding(get: {
                        showAwardSheetFor != nil
                    }, set: { show in
                        if show {
                            showAwardSheetFor = award
                        } else {
                            showAwardSheetFor = nil
                        }
                    }))
                }
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("\(type)Section")
    }
    
    func title(awardType: AwardType) -> LocalizedStringResource {
        switch awardType {
        case .freeNightAward:
                LocalizedStringResource(
                    "Free Night Awards",
                    bundle: .atURL(Bundle.module.bundleURL)
                )
        case .nightlyUpgrade:
                LocalizedStringResource(
                    "Nightly Upgrade Awards",
                    bundle: .atURL(Bundle.module.bundleURL)
                )
        }
    }
}

#Preview("Rewards Screen", traits: .loyalty, .chinese) {
    NavigationStack {
        RewardsScreen()
    }
    .tint(LoyaltyTier.platinum.tintColor())
}
