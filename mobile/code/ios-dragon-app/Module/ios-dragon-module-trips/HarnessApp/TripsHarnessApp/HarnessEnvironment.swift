//
//  HarnessEnvironment.swift
//  TripsHarnessApp
//
//  Created by Bain Kennedy on 03/25/2025
//

import Foundation
import SwiftUI 
import UXL 
import MarriottTrips
import Loyalty
import Combine
import Common
import CommonData
import CoreTestUtilities

enum HarnessTab {
    case config
    case trips
    case settings
    case userPrefs
    case testNotifications
}

@Observable
@MainActor
class HarnessEnvironment {
    let apolloService: ApolloGQLService
    var loyaltyModule: LoyaltyModule?
    var tripsModule: TripsModule?
    let authEnvironment: AuthEnvironment
    let credentialStorage: CredentialStorage?

    var selectedTab: HarnessTab = .config

    var authState: AuthState? {
        didSet {
            selectedTab = .trips
        }
    }

    init(
        configuration: ApolloGQLServiceConfiguration = .tst1Environment,
        credentialStorage: CredentialStorage? = KeychainCredentialStorage()
    ) throws {

        self.credentialStorage = credentialStorage
        let credentialManager = UXLCredentialManager(storage: credentialStorage)

        self.apolloService = try ApolloGQLService(
            configuration: configuration,
            credentialManager: credentialManager
        )
        self.authEnvironment = AuthEnvironment(
            fetcher: apolloService,
            credentialManager: credentialManager
        )

        let propertyStore = PropertyStore(uxl: self.apolloService)
        let tripsModuleConfiguration = TripsModuleConfiguration(
            uxlClient: apolloService,
            authEnvironment: authEnvironment,
            delegate: MockTripsModuleDelegate(),
            propertyStore: propertyStore
        )

        self.tripsModule = TripsModule(configuration: tripsModuleConfiguration)

        let loyaltyModuleConfig = LoyaltyModuleConfiguration(
            fetcher: self.apolloService,
            authEnvironment: authEnvironment,
            credentialManager: credentialManager,
            propertyStore: propertyStore,
            delegate: self
        )
        self.loyaltyModule = LoyaltyModule(configuration: loyaltyModuleConfig)
        
        // HarnessEnvironment needs to observe auth state to switch tabs on login
        Task {
            await authEnvironment.register(module: self)
        }

        LaunchArgument.setUpForUITests()
    }

    var loggedIn: Bool {
        switch authState {
        case .loggedIn: return true
        default: return false
        }
    }

    func tripsView() -> some View {
        tripsModule?.mainView()
    }

    func guestSignOut() {
        print("Signing Out.")
        Task { [authEnvironment] in
            try? await authEnvironment.signOut()
        }
    }
}


// MARK: - LoyaltyModuleDelegate
extension HarnessEnvironment: LoyaltyModuleDelegate {
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String], prequalFilter: String) async throws -> CommonData.CobrandModel? {
        nil
    }
    
    nonisolated func personalInfoUpdated() {
        print("Personal info udpated")
    }
    
    nonisolated func requestHotelDetail(with propertyCode: String) -> any View {
        Text(propertyCode) // TODO: fix dummy implementation
    }
    
    func isPropertyInWishlist(propertyId: String) async -> Bool {
        return false
    }
    
    nonisolated func showWishlistSelection(for propertyId: String) {
        
    }
    
    nonisolated func loyaltyModuleDidUpdateGuestInfo(_ loyaltyInfo: SharedLoyaltyInfo) {
        Task { @MainActor in
            self.tripsModule?.loggedInUser(loyaltyInfo)
        }
    }
    
    nonisolated func loyaltyModuleDidSignOut() {
        Task { @MainActor in
            self.tripsModule?.loggedInUser(nil)
        }
    }
    
    nonisolated func requestTripsExperience() {
        
    }
    
    nonisolated func switchToShopSuggestionScreen() {}
    
    nonisolated func loadRecentPropertyIds() -> [String] {
        []
    }
    
    func appVersion() -> String {
        ""
    }
    
    func appBasicCredentail() -> BasicCredential {
        BasicCredential(clientId: "", clientSecret: "")
    }
    
    func refreshGuestCredential() async {
    }
}

extension HarnessEnvironment: AuthAwareObserver {

    nonisolated func observeAuthState(
        _ stream: some AsyncSequence<AuthState, Never>
    ) async {
        for await authState in stream {
            await updateAuthState(authState)
        }
    }

    private func updateAuthState(_ state: AuthState) {
        self.authState = state
    }

}

extension ApolloGQLServiceConfiguration {

    static var devEnvironment: ApolloGQLServiceConfiguration {
        .init(
            url: LaunchArgument.setUpMockGraphQL(
                defaultURL: "https://gatewaydsapdev2.marriott.com/v1/graph/ci"
            ),
            clientId: "marriott_ios",
            clientSecret:
                "We1THVeH2keikRKtb3pJTTYbSnSfomzAHTO3ho0aNqqdIuEP9Bw7EL7rS5C6pson"
        )
    }
}

extension MockTripsModuleDelegate: @preconcurrency @retroactive PropertyWishlistManager {
    @MainActor
    public func launchWishlistExperience(propertyId: String, completion: ((String?) -> Void)?) {}
    
    @ViewBuilder
    public func propertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View {
        // Show the wishlist selection view
        WishlistSelectionView(
            propertyId: propertyId
        ) { propertyId in
            if let propertyId: String {
                if self.wishlistStorage[propertyId] == nil {
                    self.saveWishlistStorage(with: propertyId, and: true)
                } else {
                    self.saveWishlistStorage(with: propertyId, and: !(self.wishlistStorage[propertyId] ?? true))
                }
                if self.wishlistStorage[propertyId] == true {
                    completion?("\(propertyId) has been addded for wishlist")
                } else {
                    completion?(nil)
                }
            }
        }
    }
    
    nonisolated public func isPropertyInWishlist(propertyId: String) async -> Bool {
        await wishlistStorage[propertyId] == true
    }
    
    nonisolated public func arePropertiesInWishlist(propertyIds: [String]) async -> [Bool] {
        propertyIds.map { wishlistStorage[$0] == true }
    }
    
    func saveWishlistStorage(with key: String, and value: Bool) {
        self.wishlistStorage[key] = value
    }
}

struct WishlistSelectionView: View {
    @Environment(\.dismiss) var dismiss
    
    let propertyId: String
    let completion: ((String?) -> Void)?
    
    var body: some View {
        HStack {
            Text(propertyId)
            Button("Toggle Favorite") {
                dismiss()
                completion?(propertyId)
            }
        }
        .presentationDetents([.medium, .large])
    }
}
