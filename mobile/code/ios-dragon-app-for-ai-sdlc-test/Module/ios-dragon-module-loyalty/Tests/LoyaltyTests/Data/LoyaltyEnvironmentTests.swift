//
//  LoyaltyEnvironmentTests.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/24/24.
//

import Testing
@testable import Loyalty
import UXL

@Test("Login Test")
func quickLoginTest() async throws {
    
    let config = ApolloGQLServiceConfiguration.tst1Environment
    let credentialManager = UXLCredentialManager()
    let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
    
   
    #expect(apolloService != nil)
    
}
