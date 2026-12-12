//
//  VerifiedSpecialRateScreen.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/11.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct VerifiedSpecialRateScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.analytics) var analytics
    
    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            Text(LocalizedStringResource.Settings.qrvPageSubtitle)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("subtitle")
            VStack(alignment: .leading) {
                if let eligibleRates = loyaltyEnvironment.userRelationshipInfo?.rates, !eligibleRates.isEmpty {
                    ForEach(Array(eligibleRates.enumerated()), id: \.offset) { index, rate in
                        rateItemView(with: rate, isHiddenDivider: index == eligibleRates.count - 1)
                    }
                }
            }
            .padding(.top, 0)
            Spacer()
        }
        .appMargin()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .scaffold(largeTitle: LocalizedStringResource.Settings.settingsVerifiedSpecialRate.toString())
        .background (.theme.background.content)
        .hideBonvoyTabBar()
        .trackViewAnalytics(for: .onAppear, {
            LoyaltyAnalytics.VerifiedSpecialRate.screenViewed
        })
    }
    
    func rateItemView(with rate: QualifiedRateDetail, isHiddenDivider: Bool) -> some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            Button {
                if let manageRateUrlConfigKey = rate.manageRateUrlConfigKey,
                   let link = AppLinkName(rawValue: manageRateUrlConfigKey),
                   let urlPath = appConfig.link(for: link),
                   let url = URL(string: urlPath) {
                    loyaltyEnvironment.navigateToWrapperWebView(url: url)
                    analytics.track(event: LoyaltyAnalytics.VerifiedSpecialRate.manageCTA)
                }
            } label: {
                HStack(alignment: .top, space: .spaceLarge) {
                    Image("VerifiedRates", bundle: .module)
                        .resizable()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("verifiedRateIcon")
                    VStack(alignment: .leading) {
                        Text(rate.description)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                            .fixedSize(horizontal: false, vertical: true)
                            .accessibilityIdentifier("rateDescription")
                        if rate.manageRateUrlConfigKey != nil {
                            navigationButton
                        }
                    }
                    Spacer()
                }
            }
            .disabled(rate.manageRateUrlConfigKey == nil)
            if !isHiddenDivider {
                Divider()
            }
        }
        .padding(.top, .space.demiLarge)
    }
    
    @ViewBuilder
    private var navigationButton: some View {
        HStack(spacing: .space.small) {
            Text(LocalizedStringResource.Settings.qrvManagerText)
                .textStyle(.buttonSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("manageTitle")
            Image.icon(.system(type: .arrow_forward),
                       size: .small,
                       color: ThemeStyleToken.Icon.default)
            .accessibilityIdentifier("manageIcon")
        }
        .accessibilityElement(children: .combine)
        .accessibilityIdentifier("manageButton")
    }
}


#Preview("Verified Special Rate Screen", traits: .loyalty, .chinese) {
    NavigationStack {
        VerifiedSpecialRateScreen()
    }
}
