//
//  File.swift
//  UXL
//
//  Created by Alan Downs on 12/6/24.
//

import Foundation

public protocol CredentialRefreshDelegate: AnyObject, Sendable {
    func performRefresh(with refreshToken: String) async -> Credentials?
}


actor OldCredentialService {
    static let shared = OldCredentialService()
    
    let tag = "cn.marriott.library.uxl".data(using: .utf8)!
    
    var credentials: Credentials? = nil

    private var isRefreshing = false
    private var refreshContinuations = [CheckedContinuation<Bool, Never>]()
    
    /// Refresh Delegate To Handle the specific Refresh
    public weak var refreshDelegate: CredentialRefreshDelegate?
    
    init() {
//        (self.credentialData, self.credentialDataContinuation) = AsyncStream.makeStream(of: Credentials?.self)
        
//        Task {
//            let _ = try? await retrieve()
//        }
   }
    
    @discardableResult
    func store(customerId: String, alternateCustomerId: String, accessToken: String, idToken: String, refreshToken: String) async throws -> Credentials {
        let credentials = Credentials(customerId: customerId, alternateCustomerId: alternateCustomerId, accessToken: accessToken, idToken: idToken, refreshToken: refreshToken)
        let encodedCredentials = try credentials.encode()
        
        let storeQuery: [String: Any] = [
            kSecClass as String: kSecClassKey,
            kSecAttrApplicationTag as String: tag,
            kSecValueData as String: encodedCredentials as Data
        ]
        
        let status = SecItemAdd(storeQuery as CFDictionary, nil)
        
        if status == errSecDuplicateItem {
            try await update(customerId: customerId, alternateCustomerId: alternateCustomerId, accessToken: accessToken, idToken: idToken, refreshToken: refreshToken)
        } else if status != errSecSuccess {
            throw CredentialServiceError.storeError
        }
        
        self.credentials = credentials
        return credentials
    }
    
    @discardableResult
    func update(customerId: String, alternateCustomerId: String, accessToken: String, idToken: String, refreshToken: String) async throws -> Credentials {
        let credentials = Credentials(customerId: customerId, alternateCustomerId: "",  accessToken: accessToken, idToken: idToken, refreshToken: refreshToken)
        let encodedCredentials = try credentials.encode()
        
        let updateQuery: [String: Any] = [
            kSecClass as String: kSecClassKey,
            kSecAttrApplicationTag as String: tag,
        ]
        
        let attributes: [String: Any] = [
            kSecValueData as String: encodedCredentials as Data
        ]
        
        let status = SecItemUpdate(updateQuery as CFDictionary, attributes as CFDictionary)
        
        if status == errSecItemNotFound {
            throw CredentialServiceError.notFound
        } else if status != errSecSuccess {
            throw CredentialServiceError.updateError
        }
        
        self.credentials = credentials
        return credentials
    }
    
    func retrieve() async throws -> Credentials {
        if let credentials {
            return credentials
        }
        
        let readQuery: [String: Any] = [
            kSecClass as String: kSecClassKey,
            kSecAttrApplicationTag as String: tag,
            kSecMatchLimit as String: kSecMatchLimitOne,
            kSecReturnData as String: kCFBooleanTrue as Any
        ]
        
        var itemCopy: AnyObject?
        let status = SecItemCopyMatching(readQuery as CFDictionary, &itemCopy)
        
        if status == errSecItemNotFound {
            throw CredentialServiceError.notFound
        } else if status != errSecSuccess {
            throw CredentialServiceError.retrieveError
        }
        
        guard let data = itemCopy as? Data else {
            throw CredentialServiceError.dataError
        }

        let credentials = try Credentials.decode(from: data)
        self.credentials = credentials
        
        return credentials
    }
    
    func clear() async throws {
        credentials = nil
        
        let deleteQuery: [String: Any] = [
            kSecClass as String: kSecClassKey,
            kSecAttrApplicationTag as String: tag,
        ]
        
        let status = SecItemDelete(deleteQuery as CFDictionary)
        guard status == errSecSuccess else {
            throw CredentialServiceError.deleteError
        }
    }
    
    public func refreshIfNeeded() async -> Bool {
        guard let refreshDelegate = refreshDelegate else {
            return false
        }
        
        if isRefreshing {
            return await withCheckedContinuation { continuation in
                refreshContinuations.append(continuation)
            }
        }
        
        guard let refreshToken = credentials?.refreshToken else {
            return false
        }
            
        isRefreshing = true
        let newRefreshToken = await refreshDelegate.performRefresh(with: refreshToken)
        isRefreshing = false
        
        let haveRefreshToken = newRefreshToken != nil
        refreshContinuations.forEach { $0.resume(returning: haveRefreshToken) }
        refreshContinuations.removeAll()
        
        return haveRefreshToken
        
    }
}

public struct Credentials: Sendable, Codable {
    let customerId: String
    let alternateCustomerId: String
    let accessToken: String
    let idToken: String
    let refreshToken: String
    
    init(customerId: String, alternateCustomerId: String, accessToken: String, idToken: String, refreshToken: String) {
        self.customerId = customerId
        self.alternateCustomerId = alternateCustomerId
        self.accessToken = accessToken
        self.idToken = idToken
        self.refreshToken = refreshToken
    }
    
    func encode() throws -> Data {
        let encoder = JSONEncoder()
        return try encoder.encode(self)
    }
    
    static func decode(from data: Data) throws -> Credentials {
        let decoder = JSONDecoder()
        return try decoder.decode(Credentials.self, from: data)
    }
    
    static func refreshPrevious(current: Credentials, accessToken: String, idToken: String, refreshToken: String) -> Credentials {
        let credential = Credentials(customerId: current.customerId,
                                     alternateCustomerId: current.alternateCustomerId,
                                     accessToken: accessToken,
                                     idToken: idToken,
                                     refreshToken: refreshToken)
        
        return credential
    }
}

enum CredentialServiceError: Error {
    case storeError
    case updateError
    case retrieveError
    case deleteError
    case notFound
    case dataError
}

