//
//  ContentView.swift
//  LoyaltyHarnessApp
//
//  Created by Bain Kennedy on 10/3/24.
//

import SwiftUI
import UXL
import CommonUI
@testable import Loyalty


enum LoyaltyHarnessTabItem: TabBarItem {
    case config
    
    case trips
    case account
    
    var icon: TabBarIcon {
        switch self {
        case .config:
            return .systemImage(name: "gear")
        case .account:
            return .systemImage(name: "person")
        case .trips:
            return .systemImage(name: "airplane")
        }
    }
    
    var selectedIcon: TabBarIcon {
        switch self {
        case .config:
            return .systemImage(name: "gear")
        case .account:
            return .systemImage(name: "person.fill")
        case .trips:
            return .systemImage(name: "airplane")
        }
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .config:
            return LocalizedStringResource("Config")
        case .account:
            return LocalizedStringResource("Account")
        case .trips:
            return LocalizedStringResource("Trips")
        }
    }
}

enum LoyaltyTestNaviation {
    case wishlist
}

extension LoyaltyTestNaviation: NavigationDestination {
    var view: some View {
        switch self {
        case .wishlist:
            WishlistScreen()
        }
    }
}

struct ContentView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(MainEnvironment.self) var mainEnvironment
    
    var languages: String {
        Locale.availableIdentifiers.filter { $0.contains("en") } .joined(separator: "\n")
    }
    
    var body: some View {
        @Bindable var environment = mainEnvironment
        BonvoyTabView(selection: $environment.selectedTab) {
            NavigationStack {
                VStack {
                    Text("Locale: \(Locale.current.identifier)")
                    HarnessView()
                }
                .navigationDestination(for: LoyaltyTestNaviation.self) { $0.view }
            }
            .tag(LoyaltyHarnessTabItem.config)
            
            mainEnvironment.loyaltyMainView()
                .tag(LoyaltyHarnessTabItem.account)
            
            NavigationStack {
                TripsTabView()
                    .navigationTitle("My Trips")
            }
            .tag(LoyaltyHarnessTabItem.trips)
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .authEnvironment(mainEnvironment.authServices)
        .environment(\.fetcher, mainEnvironment.fetcher)
        .snackbarContainer()
        .sheet(isPresented: $environment.showingWishlistModal) {
            if let propertyId = environment.wishlistPropertyId,
               let loyaltyModule = environment.loyaltyModule {
                // Show the wishlist selection view
                WishlistSelectionView(
                    propertyId: propertyId,
                    completion: mainEnvironment.wishlistCompleteAction
                )
                .environment(loyaltyModule.wishlistEnvironment)
            } else {
                Text("Loading...")
            }
        }
    }
}


struct HarnessView: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.authEnvironment) var authEnvironment
    
    @State var showWishlist: Bool = false
    
    var body: some View {
        VStack {
            Text("Harness App Config or Information")
            
            if mainEnvironment.loggedIn {
                Button {
                    Task {
                        mainEnvironment.guestSignOut()
                        try? await authEnvironment.signOut()
                    }
                } label: {
                    Text("Sign Out")
                }
                .buttonStyle(.borderedProminent)
                
//                NavigationLink(value: LoyaltyTestNaviation.wishlist) {
//                    Text("View Wishlists")
//                }
                
                
                
                PreviewInput()
            }
        }
        .navigationTitle(Text("Harness App"))
//        .sheet(isPresented: $showWishlist) {
//            NavigationStack {
//                WishlistScreen()
//            }
//            .environment(mainEnvironment.wishlistEnvironment)
//        }
    }
}

#Preview {
    ContentView()
        .previewMainEnvironment()
}
