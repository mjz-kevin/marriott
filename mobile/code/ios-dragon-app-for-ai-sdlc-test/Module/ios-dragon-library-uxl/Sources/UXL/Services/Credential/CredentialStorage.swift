//
//  CredentialStorage.swift
//  UXL
//
//  Created by Bain Kennedy on 1/7/25.
//
import Security
import Foundation

public protocol CredentialStorage: Sendable {
    func retrieveCredential() async throws -> CredentialCodable?
    func store(credential: CredentialCodable) async throws
    func clear(includeSecureCode: Bool) async throws
}

public final class MockCredentialStorage: CredentialStorage, @unchecked Sendable {
    var credential: CredentialCodable? = CredentialCodable(customerId: "1234567890",
                                                           alternateCustomerId: "alt-customer-id",
                                                           maskedSecuredCode: "".encryptionSecuredCode,
                                                           accessToken: "mocked-access-token",
                                                           refreshToken: "mocked-refresh-token",
                                                           expireTime: 300000)
    
    public init() {
        
    }
    
    public func retrieveCredential() async throws -> CredentialCodable? {
        return credential
    }
    
    public func store(credential: CredentialCodable) async throws {
        self.credential = credential
    }
    
    public func clear(includeSecureCode: Bool) async throws {
        credential = nil
    }
}

public final class KeychainCredentialStorage: CredentialStorage {
    let serviceTag = "cn.marriott.ios.tokenstorage"
    
    public init() {}
    
    public func retrieveCredential() async throws -> CredentialCodable? {
        let query = [
            kSecClass: kSecClassGenericPassword,
            kSecAttrService: serviceTag,
            kSecAttrAccount: "currentUser", // <-- Do we want this to be bound to current customer Id?
            kSecReturnData: true
            
        ] as CFDictionary
        
        var result: AnyObject?
        SecItemCopyMatching(query, &result)

        guard let data = (result as? Data) else {
            return nil
        }
        
        let jsondecoder = JSONDecoder()
        let credentialCodable = try jsondecoder.decode(CredentialCodable.self, from: data)
        return credentialCodable
    }
    
    public func store(credential: CredentialCodable) async throws {
        let jsonEncoder = JSONEncoder()
        let data = try jsonEncoder.encode(credential)
        
        let query = [
            kSecValueData: data,
            kSecClass: kSecClassGenericPassword,
            kSecAttrService: serviceTag,
            kSecAttrAccount: "currentUser" // <-- Do we want this to be bound to current customer Id?
        ] as CFDictionary
        
        let status = SecItemAdd(query, nil)
        
        if status == errSecDuplicateItem {
            // Item already exists, update it
            let query = [
                kSecClass: kSecClassGenericPassword,
                kSecAttrService: serviceTag,
                kSecAttrAccount: "currentUser" // <-- Do we want this to be bound to current customer Id?
            ] as CFDictionary
            
            let attributesToUpdate = [kSecValueData: data] as CFDictionary
            let status = SecItemUpdate(query, attributesToUpdate)
            
            if status != errSecSuccess {
                UXLUtility.log("Error Updating Duplicate: \(status)", .error)
                throw KeychainError.updateFailed
            }
        } else if status != errSecSuccess {
            UXLUtility.log("Error: \(status)")
            let errorDescription = keychainErrorDescription(for: status)
            UXLUtility.log("Keychain error: \(errorDescription)")

            throw KeychainError.storeFailed
        }
    }
    
    public func clear(includeSecureCode: Bool) async throws {
        // will keep the member id in keychain while sign out, need it to sign in again next time
        var credential = try await retrieveCredential()
        credential?.clear(includeSecureCode: includeSecureCode)
        if let credential {
            try await store(credential: credential)
        }
    }
}


public enum KeychainError: Error {
    case storeFailed
    case updateFailed
    case removeFailed
}

func keychainErrorDescription(for status: OSStatus) -> String {
    if let message = SecCopyErrorMessageString(status, nil) {
        return String(message)
    }
    return "Unknown error code: \(status)"
}
