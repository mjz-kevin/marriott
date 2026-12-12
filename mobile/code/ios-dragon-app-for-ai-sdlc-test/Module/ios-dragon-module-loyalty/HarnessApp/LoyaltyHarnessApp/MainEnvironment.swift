//
//  MainEnvironment.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/23/24.
//

import Foundation
import SwiftUI
import Combine
import UXL
import Loyalty
import CoreTestUtilities
import Common
import CommonData
import MBoxes

@MainActor
@Observable
class MainEnvironment: LoyaltyModuleDelegate {
    func personalInfoUpdated() {
        print("Personal info updated")
    }
    
    let credentialManager: CredentialManagerActor
    let fetcher: ApolloGQLService
    let authServices: AuthEnvironment
    
    var loyaltyModule: LoyaltyModule?
    var selectedTab: LoyaltyHarnessTabItem = .account
    
    var loggedIn: Bool = false
    var sharedLoyaltyInfo: SharedLoyaltyInfo?
    var showingWishlistModal: Bool = false
    var wishlistPropertyId: String?
    var wishlistCompleteAction: ((String?) -> Void)? = nil

    var cancellables: Set<AnyCancellable> = .init()
    
    var selectedTabBinding: Binding<LoyaltyHarnessTabItem> {
        Binding(
            get: { self.selectedTab },
            set: { self.selectedTab = $0 }
        )
    }
        
    static var useMock: Bool { false }
    
    init(configuration: ApolloGQLServiceConfiguration = .harnessAppEnvironment, credentialManager: CredentialManagerActor = .withKeychain) {
        defer { Mbox.configure(with: self) }
        self.credentialManager = credentialManager
        self.fetcher = try! ApolloGQLService(configuration: configuration,
                                                   credentialManager: credentialManager)

        self.authServices = AuthEnvironment(fetcher: fetcher,
                                            credentialManager: credentialManager)
        
        // Let's create a quick mock fetcher.
        let mockFetcher = MockFetcher(mockRegistry: .defaultMockRegistry)
        
        let propertyStore = PropertyStore(uxl: fetcher)
        
        // Create configuration with AuthEnvironment (following Trips pattern)
        let loyaltyModuleConfig = LoyaltyModuleConfiguration(
            fetcher: Self.useMock ? mockFetcher : fetcher,
            authEnvironment: authServices,
            credentialManager: credentialManager,
            propertyStore: propertyStore,
            delegate: self  // Pass self as delegate in configuration
        )
        
        self.loyaltyModule = LoyaltyModule(configuration: loyaltyModuleConfig)
        // Module now auto-registers with AuthEnvironment during init (like Trips)
        
        // Check initial auth state
        Task {
            await authServices.checkStoredCredentials()
        }
        
        // Observe auth state changes for this HarnessApp
        Task {
            await authServices.register(module: self)
        }
        
        LaunchArgument.setUpForUITests()
    }
    
    @MainActor
    func loyaltyMainView() -> some View {
        loyaltyModule?.mainView()
    }
    
    @MainActor
    func guestSignOut() {
        Task {
            await credentialManager.clearCredential()
            
            withAnimation {
                self.selectedTab = .account
            }
        }
    }
    
    // MARK: - LoyaltyModuleDelegate
    
    nonisolated func loyaltyModuleDidUpdateGuestInfo(_ loyaltyInfo: SharedLoyaltyInfo) {
        Task { @MainActor in
            self.sharedLoyaltyInfo = loyaltyInfo
            print("Received loyalty info update:")
            print("  Member: \(loyaltyInfo.memberNumber)")
            print("  Points: \(loyaltyInfo.currentPointsBalance)")
            print("  Awards: \(loyaltyInfo.awardsCount)")
            print("  Tier: \(loyaltyInfo.tierLevel)")
            print("  Name: \(loyaltyInfo.formattedName())")
        }
    }
    
    nonisolated func loyaltyModuleDidSignOut() {
        Task { @MainActor in
            self.sharedLoyaltyInfo = nil
            print("Loyalty module signed out")
        }
    }
    
    nonisolated func requestTripsExperience() {
        Task { @MainActor in
            print("Requesting navigation to Trips experience")
            // Switch to the trips tab
            withAnimation {
                self.selectedTab = .trips
            }
        }
    }
    
    nonisolated func requestHotelDetail(with propertyCode: String) -> any View {
        Text(propertyCode)
    }
    
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String], prequalFilter: String) async throws -> CobrandModel? {
        CobrandModel(
            analyticsName: "CCOFFER-CN-NBNK-mobile_app_3_0_home_co_brand_card-NRPC-EVRGN",
            imageURL: URL(string: "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/cobrand-cards/assets/pdt-cardDays-1500x1404-957961178720116.png"),
            imageAltTag: "Marriott Credit Card",
            headlineText: "万豪旅享家信用卡",
            bodyText: "三种卡别，畅享精彩旅行 条款适用。",
            callToActionText: nil,
            destinationURL: "https://www.marriott.com.cn/credit-cards.mi"
        )
    }
    
    func switchToShopSuggestionScreen() {
        print("Switch to Shop Suggestion Screen")
    }
    
    func loadRecentPropertyIds() -> [String] {
        []
    }
    
    func appVersion() -> String {
        "11.6.0-1000"
    }
    
    func appBasicCredentail() -> BasicCredential {
        BasicCredential(clientId: "", clientSecret: "")
    }
    
    func refreshGuestCredential() async {
    }
}

extension View {
    func previewMainEnvironment(config: ApolloGQLServiceConfiguration = .tst1Environment) -> some View {
        let mainEnvironment = MainEnvironment(configuration: config)
        
        return self
            .environment(mainEnvironment)
            .previewLocale("en_US")
            
    }
}

// MARK: - AuthAwareObserver
extension MainEnvironment: AuthAwareObserver {
    nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            await MainActor.run {
                switch state {
                case .loggedIn:
                    self.loggedIn = true
                case .loggedOut:
                    self.loggedIn = false
                case .authenticating, .unknown:
                    break
                }
            }
        }
    }
}

extension MainEnvironment: @preconcurrency PropertyWishlistManager {
    func propertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View {
        EmptyView()
    }
    
    nonisolated func launchWishlistExperience(propertyId: String, completion: ((String?) -> Void)?) {
        Task { @MainActor in
            self.wishlistPropertyId = propertyId
            self.showingWishlistModal = true
            self.wishlistCompleteAction = completion
        }
    }
    
    nonisolated func isPropertyInWishlist(propertyId: String) async -> Bool {
        // Check if property is in any wishlist
        // This will be implemented when we connect to WishlistEnvironment
        let isPropertyIn: Bool = await self.loyaltyModule?.wishlistEnvironment.isPropertyInWishlists(propertyId) ?? false
        return isPropertyIn
    }
    
    nonisolated func arePropertiesInWishlist(propertyIds: [String]) async -> [Bool] {
        await self.loyaltyModule?.wishlistEnvironment.arePropertiesInWishlists(propertyIds)
            ?? Array(repeating: false, count: propertyIds.count)
    }
}

extension ApolloGQLServiceConfiguration {
    static var harnessAppEnvironment: ApolloGQLServiceConfiguration {
        .tst1Environment.copyConfig(url: LaunchArgument.setUpMockGraphQL(defaultURL: "https://gatewaydsaptst1.marriott.com/v1/graph/ci"))
    }
}

extension MainEnvironment: @preconcurrency MboxDelegate {
    var defaultParameter: [MBoxes.Mbox.Parameter : String] {
        [
            .memberCity : sharedLoyaltyInfo?.contactInfo?.address.city ?? "",
            .memberCountry : "CN",
//            .memberStateProvince : sharedLoyaltyInfo?.contactInfo?.address.province ?? ""
        ]
    }
}
