//
//  WalletScreen.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonUI
import CommonData
import MBoxes

struct WalletScreen: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.appConfig) private var appConfig
    @Environment(\.openURL) private var openURL
    @Environment(\.analytics) var analytics

    @State private var showMorePointsOptionsSheet = false
    @State private var shouldReopenMorePointsSheetOnReturn = false
    @State private var cobrandModel: CobrandModel?
    @State private var webURL: URL?

    var body: some View {
        @Bindable var environment = loyaltyEnvironment

        TrackableScrollView(title: LocalizedStringResource.Settings.settingsWallet) {
            VStack(alignment: .leading, spacing: 0) {
                WalletCarouselView()
                WalletDetailSectionView(
                    cobrandModel: cobrandModel,
                    onCobrandLinkOpen: openLink
                )
            }
            .padding(.top, SpaceToken.spaceMedium.size)
        }
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button {
                    analytics.track(event: LoyaltyAnalytics.WalletDetail.moreOptionsCTA)
                    showMorePointsOptionsSheet = true
                } label: {
                    Image(icon: .system(type: .more))
                }
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                .buttonStyle(.plain)
                .accessibilityIdentifier("walletMoreOptionsButton")
            }
        }
        .sheetAdaptable(isPresented: $showMorePointsOptionsSheet) {
            WalletMorePointsOptionsSheet(
                onClose: {
                    shouldReopenMorePointsSheetOnReturn = false
                    showMorePointsOptionsSheet = false
                },
                onSelect: { option in
                    showMorePointsOptionsSheet = false
                    switch option {
                    case .redeemPoints, .earnPoints: break
                    case .buyPoints, .buyGiftPoints, .transferPoints, .doublePoints, .donatePoints:
                        shouldReopenMorePointsSheetOnReturn = true
                    }
                    DispatchQueue.main.async {
                        navigateForMorePointsOption(option)
                    }
                }
            )
        }
        .onChange(of: loyaltyEnvironment.navigationControl.pathCount) { previousCount, currentCount in
            guard shouldReopenMorePointsSheetOnReturn, currentCount < previousCount else { return }
            presentMorePointsSheetAfterReturningFromOption()
        }
        .navigationDestination(for: PaymentMethodDestinations.self) { $0.view }
        .task {
            guard cobrandModel == nil else { return }
            cobrandModel = try? await loyaltyEnvironment.delegate?.cobrand(
                Mbox.Name.CNAPP_AccountLoyaltyCoBrand,
                mboxParameters: [:],
                prequalFilter: CobrandModel.PrequalFilter.nonrespath
            )
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
        .loyaltyCardSheet(isPresented: $environment.showLoyaltyCard, loyaltyEnvironment: loyaltyEnvironment)
        .presentGiftCardNudge(shouldPresentNudge: true, loyaltyEnvironment: loyaltyEnvironment)
        .background {
            colorTheme.backgroundColor.contentBackground.colorValue
                .ignoresSafeArea(edges: .bottom)
        }
        .hideBonvoyTabBar()
        .trackViewAnalytics(for: .onAppear) {
            LoyaltyAnalytics.WalletDetail.screenViewed
        }
    }

    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }

    private func presentMorePointsSheetAfterReturningFromOption() {
        guard shouldReopenMorePointsSheetOnReturn else { return }
        shouldReopenMorePointsSheetOnReturn = false
        DispatchQueue.main.async {
            showMorePointsOptionsSheet = true
        }
    }
    
    private func trackMorePointsOption(for option: WalletMorePointsOption) {
        switch option {
        case .earnPoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.earnPointsCTA)
        case .redeemPoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.redeemPointsCTA)
        case .buyGiftPoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.buyAndGiftPointsCTA)
        case .buyPoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.buyPointsCTA)
        case .transferPoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.transferPointsCTA)
        case .doublePoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.multiplyPointsCTA)
        case .donatePoints: analytics.track(event: LoyaltyAnalytics.WalletDetail.donatePointsCTA)
        }
    }

    private func navigateForMorePointsOption(_ option: WalletMorePointsOption) {
        switch option {
        case .redeemPoints:
            openURL(Deeplink.redeem)
        case .earnPoints:
            openURL(Deeplink.earn)
        case .buyPoints, .buyGiftPoints, .transferPoints, .doublePoints, .donatePoints:
            guard
                let urlString = appConfig.link(for: option.appLinkName, locale: "zh"),
                let url = URL(string: urlString)
            else {
                return
            }
            loyaltyEnvironment.navigateToWrapperWebView(url: url)
        }
        trackMorePointsOption(for: option)
    }
}

#Preview("Wallet", traits: .loyalty, .chinese) {
    WalletScreen()
}
