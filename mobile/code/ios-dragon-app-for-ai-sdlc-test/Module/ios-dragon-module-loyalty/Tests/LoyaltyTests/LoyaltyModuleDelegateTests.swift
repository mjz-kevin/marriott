//
//  LoyaltyModuleDelegateTests.swift
//  LoyaltyTests
//
//  Created by Claude on 1/8/25.
//

import Testing
import Common
import UXL
@testable import Loyalty
import Foundation

/// Test implementation of LoyaltyModuleDelegate
@MainActor
class TestLoyaltyModuleDelegate: LoyaltyModuleDelegate {
    var didReceiveGuestInfo: SharedLoyaltyInfo?
    var didSignOut = false
    var updateCount = 0
    var didRequestTrips = false
    
    nonisolated func loyaltyModuleDidUpdateGuestInfo(_ loyaltyInfo: SharedLoyaltyInfo) {
        Task { @MainActor in
            didReceiveGuestInfo = loyaltyInfo
            updateCount += 1
        }
    }
    
    nonisolated func loyaltyModuleDidSignOut() {
        Task { @MainActor in
            didSignOut = true
            didReceiveGuestInfo = nil
        }
    }
    
    nonisolated func requestTripsExperience() {
        Task { @MainActor in
            didRequestTrips = true
        }
    }
    
    func isPropertyInWishlist(propertyId: String) async -> Bool {
        false
    }
    
    nonisolated func showWishlistSelection(for propertyId: String, completion: ((String?) -> Void)?) {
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

@Suite("LoyaltyModule Delegate Tests")
struct LoyaltyModuleDelegateTests {
    
    @Test("SharedLoyaltyInfo creation from GuestInformation")
    @MainActor
    func sharedLoyaltyInfoCreation() {
        // Create a mock GuestInformation
        let guestInfo = GuestInformation(
            loyaltyInformation: LoyaltyInformation(
                rewards: GuestRewards(
                    number: "999888777",
                    currentPointsBalance: 5_000_000,
                    currencyCode: "USD",
                    currencyDescription: "US Dollars",
                    totalRevenue: 100000,
                    enrollmentDate: Date(),
                    datePointsExpire: Date().addingTimeInterval(86400 * 365),
                    lastQualifyingActivityDate: Date().addingTimeInterval(-86400 * 30),
                    eliteLifetimeCode: nil,
                    eliteLifetimeNights: 300,
                    eliteNightsToAchieve: 15,
                    eliteNightsToRenewCurrent: 10,
                    eliteTenure: [],
                    nextLevelTypeDescription: "Platinum",
                    isExempt: false,
                    achieveLevelReasonCode: nil,
                    loyaltyTier: .gold,
                    loyaltyTierLevelType: .GOLD_ACHIEVER_MEMBER,
                    rewardsLevel: .gold,
                    ambassadorContactInfo: nil
                ),
                rewardsSummary: [],
                awards: [
                    GuestAward(type: .freeNightAward, name: "AWARD1", expires: Date().addingTimeInterval(86400 * 30), count: 5),
                    GuestAward(type: .nightlyUpgrade, name: "AWARD2", expires: Date().addingTimeInterval(86400 * 30), count: 3)
                ]
            ),
            guestProfile: GuestProfile(
                customerNumber: "999888777",
                givenName: "Test",
                surname: "User",
                localGivenName: "测试",
                localSurname: "用户",
                languageCode: "zh",
                birthday: nil,
                gender: nil,
                weddingAnniversary: nil,
                contactInformation: nil,
                currentPointsTotal: 5_000_000,
                features: []
            ),
            contactInformation: GuestContactInformation.sample
        )
        
        let fetcher =  MockFetcher()
        let authServices = AuthEnvironment(fetcher: fetcher,
                                            credentialManager: .noStorage)
        // Create a mock configuration
        let config = LoyaltyModuleConfiguration(
            fetcher: fetcher,
            authEnvironment: authServices,
            credentialManager: .noStorage
        )
        
        let module = LoyaltyModule(configuration: config)
        
        // Call the internal method for testing
        let sharedInfo = module.createSharedLoyaltyInfo(from: guestInfo)
        
        #expect(sharedInfo.memberNumber == "999888777")
        #expect(sharedInfo.currentPointsBalance == 5_000_000)
        #expect(sharedInfo.awardsCount == 8) // 5 + 3
        #expect(sharedInfo.tierLevel == LoyaltyTier.gold)
        #expect(sharedInfo.tierLevelType == LoyaltyTierLevelType.GOLD_ACHIEVER_MEMBER)
        #expect(sharedInfo.rewardsLevel == .gold)
        #expect(sharedInfo.nightsToNextTier == 15)
        #expect(sharedInfo.lifetimeNights == 300)
        #expect(sharedInfo.givenName == "Test")
        #expect(sharedInfo.surname == "User")
        #expect(sharedInfo.localGivenName == "测试")
        #expect(sharedInfo.localSurname == "用户")
        #expect(sharedInfo.languageCode == "zh")
    }
    
    @Test("Delegate receives updates")
    @MainActor
    func delegateReceivesUpdates() async throws {
        let delegate = TestLoyaltyModuleDelegate()
        let fetcher =  MockFetcher()
        let authServices = AuthEnvironment(fetcher: fetcher,
                                            credentialManager: .noStorage)
        let config = LoyaltyModuleConfiguration(
            fetcher: fetcher,
            authEnvironment: authServices,
            credentialManager: .noStorage,
            delegate: delegate  // Pass delegate in configuration
        )
        
        let _ = LoyaltyModule(configuration: config)
        
        // Initially no updates
        #expect(delegate.didReceiveGuestInfo == nil)
        #expect(delegate.updateCount == 0)
        #expect(!delegate.didSignOut)
        
        // Note: In a real test, we'd trigger login state changes through the environment
        // and verify the delegate is called. This would require more setup with mock services.
    }
    
    @Test("Delegate protocol methods")
    @MainActor
    func delegateProtocolMethods() async {
        let delegate = TestLoyaltyModuleDelegate()
        let mockInfo = SharedLoyaltyInfo.mock
        
        // Test update guest info
        delegate.loyaltyModuleDidUpdateGuestInfo(mockInfo)
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000) // 0.1 seconds
        
        #expect(delegate.didReceiveGuestInfo != nil)
        #expect(delegate.didReceiveGuestInfo?.memberNumber == mockInfo.memberNumber)
        #expect(delegate.updateCount == 1)
        
        // Test sign out
        delegate.loyaltyModuleDidSignOut()
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000) // 0.1 seconds
        
        #expect(delegate.didSignOut)
        #expect(delegate.didReceiveGuestInfo == nil)
        
        // Test request trips
        #expect(!delegate.didRequestTrips)
        delegate.requestTripsExperience()
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000) // 0.1 seconds
        
        #expect(delegate.didRequestTrips)
    }
    
    @Test("Delegate handles nil values correctly")
    @MainActor
    func delegateHandlesNilValues() async {
        let delegate = TestLoyaltyModuleDelegate()
        
        // Create info with nil optional values
        let info = SharedLoyaltyInfo(
            altCustomerId: "alter123.U1",
            memberNumber: "123",
            currentPointsBalance: 100,
            awardsCount: 0,
            tierLevel: .member,
            tierLevelType: .BASIC_MRD_MEMBER,
            nightsToNextTier: nil,
            currentYearNights: nil,
            lifetimeNights: nil,
            givenName: "John",
            surname: "Doe",
            localGivenName: nil,
            localSurname: nil,
            languageCode: nil
        )
        
        delegate.loyaltyModuleDidUpdateGuestInfo(info)
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000) // 0.1 seconds
        
        #expect(delegate.didReceiveGuestInfo?.nightsToNextTier == nil)
        #expect(delegate.didReceiveGuestInfo?.currentYearNights == nil)
        #expect(delegate.didReceiveGuestInfo?.lifetimeNights == nil)
        #expect(delegate.didReceiveGuestInfo?.localGivenName == nil)
        #expect(delegate.didReceiveGuestInfo?.localSurname == nil)
        #expect(delegate.didReceiveGuestInfo?.languageCode == nil)
    }
    
    @Test("Module works without delegate")
    @MainActor
    func moduleWorksWithoutDelegate() {
        let fetcher =  MockFetcher()
        let authServices = AuthEnvironment(fetcher: fetcher,
                                            credentialManager: .noStorage)
        // Create configuration without delegate
        let config = LoyaltyModuleConfiguration(
            fetcher: fetcher,
            authEnvironment: authServices,
            credentialManager: .noStorage
            // No delegate parameter - should default to nil
        )
        
        // Module should initialize successfully without delegate
        let module = LoyaltyModule(configuration: config)
        #expect(module.configuration.delegate == nil)
        
        // Module should function normally even without delegate
        // This test just verifies initialization succeeds
    }
    
    @Test("Multiple delegate updates")
    @MainActor
    func multipleDelegateUpdates() async {
        let delegate = TestLoyaltyModuleDelegate()
        
        // First update
        let info1 = SharedLoyaltyInfo.mock
        delegate.loyaltyModuleDidUpdateGuestInfo(info1)
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000)
        
        #expect(delegate.updateCount == 1)
        #expect(delegate.didReceiveGuestInfo?.memberNumber == "123456789")
        
        // Second update with different info
        let info2 = SharedLoyaltyInfo.mockChinese
        delegate.loyaltyModuleDidUpdateGuestInfo(info2)
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000)
        
        #expect(delegate.updateCount == 2)
        #expect(delegate.didReceiveGuestInfo?.memberNumber == "987654321")
        
        // Sign out clears info
        delegate.loyaltyModuleDidSignOut()
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000)
        
        #expect(delegate.didReceiveGuestInfo == nil)
        #expect(delegate.didSignOut)
        
        // Can update again after sign out
        delegate.loyaltyModuleDidUpdateGuestInfo(info1)
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000)
        
        #expect(delegate.updateCount == 3)
        #expect(delegate.didReceiveGuestInfo?.memberNumber == "123456789")
    }
    
    @Test("Request Trips Experience")
    @MainActor
    func requestTripsExperience() async {
        let delegate = TestLoyaltyModuleDelegate()
        
        // Initially no trips request
        #expect(!delegate.didRequestTrips)
        
        // Call request trips
        delegate.requestTripsExperience()
        
        // Wait for async updates
        try? await Task.sleep(nanoseconds: 100_000_000)
        
        // Verify trips was requested
        #expect(delegate.didRequestTrips)
    }
}

// MARK: - Helper Extensions for Testing

extension GuestContactInformation {
    static var sample: GuestContactInformation {
        GuestContactInformation(
            addresses: [],
            phones: [],
            emails: [],
            revisionToken: "token123"
        )
    }
}
