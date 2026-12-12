//
//  CredentialManager.swift
//  UXL
//
//  Created by Bain Kennedy on 1/7/25.
//
import Foundation
import Combine


public protocol CredentialManager: Sendable {
//    var basicCredential: BasicCredential { get }
    func getAccessToken() async throws -> String?
    func getCredentialCodable() async throws -> CredentialCodable?
    // used to get the member id stored in keychain - the masked member id in sign in screen
    func getCredentialMemberName() async throws -> String?
    func getCredentialSecuredCode() async throws -> String?
    func setCredential(_ credential: CredentialCodable) async
    func updateCredential(securedCode: String) async
    func clearCredential() async
}

public struct CredentialCodable: Codable, Sendable, Hashable {
    public var customerId: String
    public var alternateCustomerId: String
    var maskedSecuredCode: Data?
    var accessToken: String
    var refreshToken: String
    var expireTime: TimeInterval
    
    // keep the customer id in the keychain, will not remove all.
    mutating func clear(includeSecureCode: Bool = false) {
        alternateCustomerId = ""
        accessToken = ""
        refreshToken = ""
        expireTime = -1
        if includeSecureCode {
            maskedSecuredCode = nil
        }
    }
    
    mutating func update(securedCode: Data) {
        self.maskedSecuredCode = securedCode
    }
}

extension CredentialCodable: GuestData {
    public var altCustomerId: String {
        alternateCustomerId
    }
}

public typealias UXLCredentialManager = CredentialManagerActor 

public actor CredentialManagerActor: CredentialManager {
    // Static Initializers
    var credentialCodable: CredentialCodable?
    
    private let storage: CredentialStorage?
    private var isFresh: Bool {
        !UserDefaults.standard.bool(forKey: "ConsentAcceptedKey")
    }
    
    private let currentSubject = CurrentValueSubject<CredentialCodable?, Never>(nil)
    
    public init(storage: CredentialStorage? = nil) {
        self.storage = storage
        Task {
            try? await checkKeychain()
        }
    }
    
    /// Check Keychain checks to see if there's a codable in storage
    public func checkKeychain() async throws {
        guard let storage, !isFresh else {
            await clearCredential()
            return
        }
        
        UXLUtility.log("Checking Credential Storage")
        if let credentialCodable = try await storage.retrieveCredential(), !credentialCodable.alternateCustomerId.isBlank() {
            await setCredential(credentialCodable)
        }
    }
    
    public func getCredentialMemberName() async throws -> String? {
        guard let storage else { return nil }
        
        if let credentialCodable = try await storage.retrieveCredential() {
            return credentialCodable.customerId
        }
        return nil
    }
    
    public func getCredentialSecuredCode() async throws -> String? {
        guard let storage else { return nil }

        if let credentialCodable = try await storage.retrieveCredential() {
            return credentialCodable.maskedSecuredCode?.decryptionSecuredCode
        }
        return nil
    }
   
    public func getAccessToken() async throws -> String? {
        return credentialCodable?.accessToken
    }
    
    public func getCredentialCodable() async throws -> CredentialCodable? {
        return credentialCodable
    }
    
    public func setCredential(_ credential: CredentialCodable) async {
        credentialCodable = credential
        currentSubject.send(credential)
        
        try? await storage?.store(credential: credential)
    }
    
    public func updateCredential(securedCode: String) async {
        guard credentialCodable != nil else {
           UXLUtility.log("updateCredential called with no active credential — ignoring")
           return
        }
        if let securedCodeData = securedCode.encryptionSecuredCode {
            credentialCodable?.update(securedCode: securedCodeData)
        }
        if let credentialCodable: CredentialCodable {
            currentSubject.send(credentialCodable)
            try? await storage?.store(credential: credentialCodable)
        }
    }
    
    public func clearCredential() async {
        credentialCodable = nil
        currentSubject.send(nil)
        
        try? await storage?.clear(includeSecureCode: isFresh)
    }
    
    public func observeGuestData() -> some AsyncSequence<(any GuestData)?, Never> {
        currentSubject
            .map { $0 as (any GuestData)? }
            .values
    }
    
    
}


public extension CredentialManager {
    var `default`: CredentialManager { CredentialManagerActor() }
    
    static var withKeychain: CredentialManagerActor { CredentialManagerActor(storage: KeychainCredentialStorage()) }
    static var noStorage: CredentialManagerActor { CredentialManagerActor() }
    static var mockStorage: CredentialManagerActor { CredentialManagerActor(storage: MockCredentialStorage()) }
}
