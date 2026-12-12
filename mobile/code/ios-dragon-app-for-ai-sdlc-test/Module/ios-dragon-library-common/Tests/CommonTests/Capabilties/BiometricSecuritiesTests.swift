//
//  BiometricSecuritiesTests.swift
//  Common
//
//  Created by Bain Kennedy on 5/15/25.
//

import Testing
@testable import Common
import LocalAuthentication

@Suite("Biometric Detection Capabilities")
struct BiometricSecuritiesTests {

    @Test
    func testDetectNone() async throws {
        var fake = FakeContext()
        fake.willEvaluate = false
        
        #expect(BiometricAuthManager(context: fake).detectBiometricType() == .none, "Should be none")
    }

    @Test
    func testDetectTouchID() async throws {
        var fake = FakeContext()
        fake.willEvaluate = true
        fake.fakeType = .touchID
        
        #expect(BiometricAuthManager(context: fake).detectBiometricType() == .touchID, "Should be Touch ID")
    }
    
    @Test
    func testDetectFaceID() async throws {
        var fake = FakeContext()
        fake.willEvaluate = true
        fake.fakeType = .faceID
        
        #expect(BiometricAuthManager(context: fake).detectBiometricType() == .faceID )
    }
}


struct FakeContext: BiometricAuthenticating {
    func evaluatePolicy(_ policy: LAPolicy, reason: String, completion: @escaping (Bool, (any Error)?) -> Void) {
        completion(true, nil)
    }
    
    var willEvaluate = true
    var fakeType: LABiometryType = .none

    func canEvaluatePolicy(_ policy: LAPolicy, error: NSErrorPointer) -> Bool {
        return willEvaluate
    }
    var biometryType: LABiometryType { fakeType }
}

