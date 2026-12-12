//
//  CredentialExpiryTests.swift
//  UXLTests
//

import Foundation
import Testing
@testable import UXL

struct CredentialExpiryTests {
    @Test func storedExpireTimeSubtractsSixtySecondBuffer() {
        let now = Date(timeIntervalSinceReferenceDate: 1_000_000)
        let credential = CredentialCodable(
            customerId: "1",
            alternateCustomerId: "alt",
            maskedSecuredCode: nil,
            accessToken: "access",
            refreshToken: "refresh",
            expiresInSeconds: 1799,
            now: now
        )
        let expected = now.addingTimeInterval(1799 - 60).timeIntervalSinceReferenceDate
        #expect(credential.expireTime == expected)
    }
    
    @Test func zeroExpiresInIsAlreadyExpired() {
        let now = Date(timeIntervalSinceReferenceDate: 1_000_000)
        let credential = CredentialCodable(
            customerId: "1",
            alternateCustomerId: "alt",
            maskedSecuredCode: nil,
            accessToken: "access",
            refreshToken: "refresh",
            expiresInSeconds: 0,
            now: now
        )
        #expect(credential.isAccessTokenExpired)
    }
    
    @Test func referenceDateExpiryIsHonored() {
        let future = Date().addingTimeInterval(1_800).timeIntervalSinceReferenceDate
        var credential = CredentialCodable(
            customerId: "1",
            alternateCustomerId: "alt",
            maskedSecuredCode: nil,
            accessToken: "access",
            refreshToken: "refresh",
            expireTime: future
        )
        #expect(credential.isAccessTokenExpired == false)
        
        credential.expireTime = Date().addingTimeInterval(-1).timeIntervalSinceReferenceDate
        #expect(credential.isAccessTokenExpired)
    }
    
    @Test func markAccessTokenExpired() {
        var credential = CredentialCodable(
            customerId: "1",
            alternateCustomerId: "alt",
            maskedSecuredCode: nil,
            accessToken: "access",
            refreshToken: "refresh",
            expiresInSeconds: 1799
        )
        #expect(credential.isAccessTokenExpired == false)
        
        credential.markAccessTokenExpired()
        #expect(credential.isAccessTokenExpired)
    }
}
