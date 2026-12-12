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
    func checkKeychain() async throws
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
    
    var isAccessTokenExpired: Bool {
        Date(timeIntervalSinceReferenceDate: expireTime) <= Date()
    }
    
    mutating func markAccessTokenExpired() {
        expireTime = Self.storedExpireTime(expiresInSeconds: 0)
    }
    
    mutating func updateTokens(accessToken: String, refreshToken: String, expiresInSeconds: Int, now: Date = Date()) {
        self.accessToken = accessToken
        self.refreshToken = refreshToken
        self.expireTime = Self.storedExpireTime(expiresInSeconds: expiresInSeconds, now: now)
    }
    
    /// Matches Android `AuthManager.ONE_MIN` and global iOS `expireDate = now + expiresIn - 60`.
    private static let expiryBuffer: TimeInterval = 60
    
    /// `expiresIn` from the backend (seconds remaining), stored as an absolute local expiry.
    fileprivate static func storedExpireTime(expiresInSeconds: Int, now: Date = Date()) -> TimeInterval {
        let buffered = TimeInterval(max(expiresInSeconds, 0)) - expiryBuffer
        return now.addingTimeInterval(buffered).timeIntervalSinceReferenceDate
    }
}

extension CredentialCodable: GuestData {
    public var altCustomerId: String {
        alternateCustomerId
    }
}

extension CredentialCodable {
    init(
        customerId: String,
        alternateCustomerId: String,
        maskedSecuredCode: Data?,
        accessToken: String,
        refreshToken: String,
        expiresInSeconds: Int,
        now: Date = Date()
    ) {
        self.init(
            customerId: customerId,
            alternateCustomerId: alternateCustomerId,
            maskedSecuredCode: maskedSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshToken,
            expireTime: Self.storedExpireTime(expiresInSeconds: expiresInSeconds, now: now)
        )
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
    
    /// Loads Keychain into memory. Does not write back; `setCredential` is the persist path.
    public func checkKeychain() async throws {
        guard let storage, !isFresh else {
            await clearCredential()
            return
        }
        
        UXLUtility.log("Checking Credential Storage")
        if let stored = try await storage.retrieveCredential(), !stored.alternateCustomerId.isBlank() {
            hydrate(stored)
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
        hydrate(credential)
        try? await storage?.store(credential: credential)
    }
    
    private func hydrate(_ credential: CredentialCodable) {
        credentialCodable = credential
        currentSubject.send(credential)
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
    
    public func observeGuestData() -> AsyncStream<(any GuestData)?> {
        AsyncStream { continuation in
            let task = Task {
                for await value in currentSubject.values {
                    continuation.yield(value)
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in
                task.cancel()
            }
        }
    }
    
    
}


public extension CredentialManager {
    var `default`: CredentialManager { CredentialManagerActor() }
    
    static var withKeychain: CredentialManagerActor { CredentialManagerActor(storage: KeychainCredentialStorage()) }
    static var noStorage: CredentialManagerActor { CredentialManagerActor() }
    static var mockStorage: CredentialManagerActor { CredentialManagerActor(storage: MockCredentialStorage()) }
}
