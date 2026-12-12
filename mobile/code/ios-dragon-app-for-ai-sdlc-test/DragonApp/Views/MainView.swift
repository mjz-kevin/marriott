//
//  MainView.swift
//  DragonApp
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI
import UXL
import Common
import CommonUI
import CommonData
import Loyalty

struct MainView: View {
    @Environment(\.appConfig) var appConfig
    @Environment(MainEnvironment.self) var mainEnvironment
    
    var body: some View {
        @Bindable var mainEnvironment = mainEnvironment
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        @Bindable var authServices = mainEnvironment.authServices
        
        safeLet(mainEnvironment.discoverModule,
                mainEnvironment.searchModule,
                mainEnvironment.deeplinkSearchModule,
                mainEnvironment.tripsModule,
                mainEnvironment.sharedEnvironment,
                mainEnvironment.loyaltyModule
        ) { discoverModule, searchModule, deeplinkSearchModule, tripsModule, sharedEnvironment, loyaltyModule in
            BonvoyTabView(selection: $mainEnvironment.selectedTab) {
                // Home Tab
                tripsModule.withNavigationEnvironment(
                    mainEnvironment.searchMainView()
                )
                .tag(BonvoyTabBarItem.home)
                
                // Discover Tab
                mainEnvironment.discoverTabView()
                    .tag(BonvoyTabBarItem.discover)
                    .bonvoyTabBadge(enabled: discoverModule.mainContentCoordinator.containsNewContent)
                
                // Trips Tab
                mainEnvironment.tripsMainView()
                    .tag(BonvoyTabBarItem.trips)
                
                // Account Tab
                mainEnvironment.loyaltyMainView()
                    .tag(BonvoyTabBarItem.account)
            }
            .environment(with: searchModule)
            .discoverEnvironment(discoverModule)
            .tripsEnvironment(tripsModule)
            .environment(mainEnvironment.searchCriteriaEnvironment)
            .deeplinkEnvironment(with: deeplinkSearchModule)
            .modifier(WebHandlingModifier(url: $mainEnvironment.webURL))
            .loyaltyEnvironment(loyaltyModule)
            .authEnvironment(mainEnvironment.authServices)
            .environment(\.loyaltyTier, sharedEnvironment.loyaltyInfo?.tierLevel)
            .environment(\.fetcher, mainEnvironment.fetcher)
            .environment(mainEnvironment.sharedEnvironment)
            .environment(\.modelContext, sharedEnvironment.propertyStore.modelContainer.mainContext)
            .snackbarContainer()
        }
        .overlay {
            notificationNudgeManager.currentNotification?.view
        }
        .authEnvironment(mainEnvironment.authServices)
        .environment(\.fetcher, mainEnvironment.fetcher)
        .snackbarContainer()
        .task(id: mainEnvironment.defaultParameter, {
            mainEnvironment.discoverModule?.reset(authServices.altCustomerId)
        })
        .task { @MainActor in
            notificationNudgeManager.loadAppConfig(appConfig)
        }
        .onChange(of: mainEnvironment.exchangeRates, initial: true) { _, newValue in
            guard !newValue.isEmpty else { return }
            mainEnvironment.bookingModule?.refresh(currencies: newValue)
            mainEnvironment.sharedEnvironment?.refresh(currencies: newValue)
        }
        .checkForceUpdate()
    }

    struct Localizable {
        static var bookPlaceholder: LocalizedStringResource {
            .init(
                "book_placeholder",
                defaultValue: "Book",
                table: "Main",
                comment: "Book tab placeholder text"
            )
        }
        
        static var wishlistsPlaceholder: LocalizedStringResource {
            .init(
                "wishlists_placeholder",
                defaultValue: "Wishlists",
                table: "Main",
                comment: "Wishlists tab placeholder text"
            )
        }
    }
}

#Preview {
    MainView()
        .environment(MainEnvironment())
}
