//
//  CredentialContainer.swift
//  UXL
//
//  Created by Bain Kennedy on 1/21/25.
//

actor CredentialContainer {
    var credential: UserCredential?
    
    let storage: CredentialStorage?
    
    init(credentialStorage: CredentialStorage?) {
        self.storage = credentialStorage
        Task {
            try? await checkKeychain()
        }
    }
    
    func setCredential(with credentialCodable: CredentialCodable) {
        self.credential = UserCredential(from: credentialCodable)
        try? storeKeychain()
    }
    
    func clearCredential() {
        self.credential = nil
        Task {
            try? await self.storage?.clear(includeSecureCode: false)
        }
    }
    
    /// Check Keychain checks to see if there's a codable in storage
    func checkKeychain() throws {
        Task {
            if let credentialCodable = try await storage?.retrieveCredential() {
                self.credential = UserCredential(from: credentialCodable)
            }
        }
    }
    
    
    /// Tries to store the credential in keychain
    func storeKeychain() throws {
        Task {
            guard let storage else {
                return
            }
            
            guard let codable = await credential?.currentCodable() else {
                return
            }
            
            try await storage.store(credential: codable)
        }
    }
}
