//
//  DragonAppTests.swift
//  DragonAppTests
//
//  Created by Bain Kennedy on 8/4/25.
//

import Testing
import SwiftUI
@testable import DragonApp

struct DragonAppTests {
   
    @MainActor
    @Test
    func testMainEnvironmentInitialization() async throws {
        // Test that MainEnvironment initializes properly
        let mainEnvironment = MainEnvironment()
        
        
        // Initially modules might be nil until async initialization completes
        #expect(mainEnvironment.loyaltyModule != nil)
    }
    

}
