//
//  UXLGuestServiceTests.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/29/25.
//


@testable import Loyalty
import Common
import Testing
import Foundation
import UXL

@Suite("Guest Services Tests")
struct UXLGuestServiceTests {
    
    @Test
    func retrieveGuestProfile() async throws {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = UXLCredentialManager()
        let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
        
        let credentialCodable = try #require(await TestAccounts.ambassadorElite.login(with: apolloService))
        
        let customerId = credentialCodable.alternateCustomerId
        
        let guestService = UXLGuestService(altCustomerId: customerId, fetcher: apolloService)
        let guestProfileResult = guestService.guestProfile()
        
        try await confirmation(expectedCount: 1) { confirm in
            for try await guestProfile in guestProfileResult {
                print("Guest Profile: \(guestProfile)")
                confirm()
            }
        }
    }
    
    
    // Because Apollo Mocks do not work with this project we need to use the fetcher to get it in the query.
    @Test
    func retrieveGuestAccountActivity() async throws {
        let mockApolloFetcher = MockFetcher(queryURLMap: ["DragonGuestAccountActivity": try #require(MockResponse.guestAccountActivity.jsonURL)])
        
        let guestService = UXLGuestService(altCustomerId: "1234567890", fetcher: mockApolloFetcher)
    
        let accountActivity = guestService.guestAccountActivity()
        
        try await confirmation { confirm in
            for try await activity in accountActivity {
                #expect(3 == activity.activities.count)
                
                confirm()
            }
        }
        
        
        
    }
    
    

    @Test
    func mapAccountActivityTest() {
        
        
//        
//        let mockActivity = Mock<AccountActivity>(
//        
//        
//        let accountActivity = Mock<LoyaltyInformation>(accountActivity:
//            
//        )
    }
}

