//
//  RewardsInfoSummaryView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import CommonUI




struct SplitGrid<Content: View>: View {
    @ViewBuilder
    let content: () -> Content

    init(@ViewBuilder content: @escaping () -> Content) {
        self.content = content
    }
    
    private let columns = [
        GridItem(.flexible(), spacing: SpaceToken.spaceLarge.size),
        GridItem(.flexible(), spacing: SpaceToken.spaceLarge.size)
    ]
    
    var body: some View {
        LazyVGrid(columns: columns, spacing: SpaceToken.spaceLarge.size) {
            content()
                .frame(maxWidth: .infinity)
        }
    }
}

struct RewardsInfoSummaryView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var body: some View {
        StandardCard(cardType: .type3) {
            VStack(alignment: .center, space: .spaceDemiLarge) {
                Text(.Rewards.rewardsInfoSummaryHeader)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("bonvoyRewardsHeader")
                SplitGrid {
                    ForEach(RewardInfo.allCases, id: \.self) { info in
                        RewardsInfoTile(info: info)
                            .accessibilityIdentifier("\(info)Tile")
                    }
                }
            }
            .safeAreaPadding(SpaceToken.appMargin.size)
        }
        .background { colorTheme.backgroundColor.contentBackground.colorValue }
        
    }
}



struct RewardsInfoTile: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig
    
    var info: RewardInfo
    
    @State private var showSheet: Bool = false
    
    var body: some View {
        Button {
            withAnimation { showSheet.toggle() }
        } label: {
            StandardCard(cardType: .type1) {
                VStack(alignment: .center, space: .spaceLarge) {
                    info.image
                        .frame(height: 67.5)
                        .accessibilityIdentifier("rewardsTileImage")
                    Text(info.tileTitle)
                        .textStyle(.subtitleSmall)
                        .multilineTextAlignment(.center)
                        .lineLimit(2, reservesSpace: true)
                        .accessibilityIdentifier("rewardsTileTitle")
                }
                .frame(maxWidth: .infinity)
                .padding(with: .spaceLarge)
            }
        }
        .buttonStyle(.plain)
        .sheetAdaptable(isPresented: $showSheet) {
            RewardsInfoSheet(info: info) {
                ctaLaunch()
            }
        }
    }
    
    func ctaLaunch() {
        Task { @MainActor in
            try? await Task.sleep(for: .seconds(1.0))
            loyaltyEnvironment.navigationControl.push(info.webNav(from: appConfig))
        }
    }
}

#Preview("Rewards Summary View", traits: .english, .loyalty) {
    @Previewable @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    ZStack {
        @Bindable var environment = loyaltyEnvironment
        BonvoyNavigationStack(navigationControl: $environment.navigationControl) {
            RewardsInfoSummaryView()
                .navigationDestination(WebNav.self)
        }
    }
}
