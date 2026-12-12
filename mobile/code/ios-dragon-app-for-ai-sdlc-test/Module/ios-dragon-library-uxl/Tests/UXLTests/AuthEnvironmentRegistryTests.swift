//
//  AuthEnvironmentRegistryTests.swift
//  UXLTests
//
//  Created by Claude on 1/7/25.
//

import Testing
import Foundation
@testable import UXL

@Suite("AuthEnvironmentRegistry Tests")
struct AuthEnvironmentRegistryTests {

    @Test
    @MainActor
    func allowsExactlyOneEnvironmentInstance() {
        #if DEBUG
        AuthEnvironmentRegistry.shared.reset()
        #endif

        let env1 = AuthEnvironment(fetcher: defaultGQLService, credentialManager: .noStorage)
        let env2 = AuthEnvironment(fetcher: defaultGQLService, credentialManager: .noStorage)

        // First installation should succeed
        #expect(AuthEnvironmentRegistry.shared.install(environment: env1, caller: "First") == nil)
        
        // Same environment should be allowed (view refresh case)
        #expect(AuthEnvironmentRegistry.shared.install(environment: env1, caller: "First") == nil)

        // Different environment should fail
        if case let .alreadyInstalled(first, second)? =
            AuthEnvironmentRegistry.shared.install(environment: env2, caller: "Second") {
            
        } else {
            Issue.record("Expected alreadyInstalled on second environment install")
        }
    }

//    @Test
//    @MainActor
//    func concurrentInstallsWithDifferentEnvironments() async {
//        #if DEBUG
//        AuthEnvironmentRegistry.shared.reset()
//        #endif
//
//        // Create multiple different environments
//        let environments = (0..<64).map { _ in
//            AuthEnvironment(fetcher: defaultGQLService, credentialManager: .noStorage)
//        }
//
//        let successes = await withTaskGroup(of: Bool.self) { group -> Int in
//            for (index, env) in environments.enumerated() {
//                group.addTask { @MainActor in
//                    AuthEnvironmentRegistry.shared.install(environment: env, caller: "Caller\(index)") == nil
//                }
//            }
//            var count = 0
//            for await ok in group where ok { count += 1 }
//            return count
//        }
//
//        // Only one environment should successfully install
//        #expect(successes == 1)
//    }
//    
//    @Test
//    @MainActor
//    func allowsRepeatedInstallsOfSameEnvironment() {
//        #if DEBUG
//        AuthEnvironmentRegistry.shared.reset()
//        #endif
//        
//        let env = AuthEnvironment(fetcher: defaultGQLService, credentialManager: .noStorage)
//        
//        // Install the same environment multiple times (simulating view refreshes)
//        for i in 0..<10 {
//            let result = AuthEnvironmentRegistry.shared.install(environment: env, caller: "Caller\(i)")
//            #expect(result == nil, "Same environment should be allowed on iteration \(i)")
//        }
//    }
}
