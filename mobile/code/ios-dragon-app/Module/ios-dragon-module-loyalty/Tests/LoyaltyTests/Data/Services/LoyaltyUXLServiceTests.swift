//
//  LoyaltyUXLServiceTests.swift
//  LoyaltyTests
//
//  Created by Bain Kennedy on 4/16/25.
//

import Testing
@testable import Loyalty

struct LoyaltyUXLServiceTests {

    @Test func queryGuestProfile() async throws {
        let mockApolloFetcher = MockFetcher(queryURLMap: ["DragonGuestProfileQuery": try #require(MockResponse.guestProfile.jsonURL)])
        
        let service = UXLService(apolloService: mockApolloFetcher)
        let guestProfile = try #require(await service.guestProfile(altCustomerId: ""))
        
        #expect(guestProfile.fullName == "Bain Kennedy".uppercased())
    }

    @Test func queryGuestWallet() async throws {
        let altCustomerId = "49B331716C313439919147877995DDCA4.U1"
        
        let mockWalletCall = MockEAPIItem(method: .GET, path: "/v3/consumers/\(altCustomerId)/payment-methods")
        
        
        let mockFetcher = MockFetcher(eapiURLMap: [mockWalletCall : try #require(MockResponse.paymentMethodsList.jsonURL)])
        
       
        let uxlService = UXLService(apolloService: mockFetcher)
        
        
        let guestWallet = try await uxlService.guestWallet(altCustomerId: altCustomerId)
        
        #expect(guestWallet.count == 2)
        
    }
    
}
