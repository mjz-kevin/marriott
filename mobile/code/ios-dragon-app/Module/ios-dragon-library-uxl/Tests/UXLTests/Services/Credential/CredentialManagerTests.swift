//
//  CredentialManagerTests.swift
//  UXL
//
//  Created by Bain Kennedy on 1/7/25.
//

import Testing
import Foundation
@testable import UXL

struct CredentialManagerTests {
    let basicCredential = BasicCredential(clientId: "fake_client", clientSecret: "fake_secret")

    @Test("Keychain Store Test", .disabled("Will not work in package without host app."))
    func keychainStoreTest() async throws {
        let keychainStorage: CredentialStorage = KeychainCredentialStorage()
        let service = UXLCredentialManager(storage: keychainStorage)
        let credentialCodable = CredentialCodable(customerId: "custId", alternateCustomerId: "altCustId", maskedSecuredCode: "".encryptionSecuredCode, accessToken: "AnAccessToken", refreshToken: "AnRefreshToken", expireTime: Date.timeIntervalSinceReferenceDate + 3600)
        try #require(await service.setCredential(credentialCodable))
    }
}
