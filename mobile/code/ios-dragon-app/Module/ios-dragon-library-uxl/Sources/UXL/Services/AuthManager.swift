//
//  AuthManager.swift
//  UXL
//
//  Created by Paul Kim on 12/17/24.
//

import Foundation

enum AuthNavigationDestination {
    
}

enum AuthError: Error {
    case noCredential
    case invalidCredential
}



actor AuthManager {
    private var currentCredential: UserCredential?
    private var refreshTask: Task<UserCredential, Error>?
    
    func validCredential() async throws -> UserCredential {
        if let handle = refreshTask {
            return try await handle.value
        }
        
        guard let credential = currentCredential else {
            throw AuthError.noCredential
        }
        
        if await credential.hasTokenExpired {
            _ = try await refreshToken()
        }

        // We need to figure out how to get the credential refreshed
        return credential
    }
    
    func refreshToken() async throws -> UserCredential {
        let credentialCodable = CredentialCodable(customerId: "", alternateCustomerId: "", maskedSecuredCode: "".encryptionSecuredCode, accessToken: "", refreshToken: "", expireTime: 0)
        
        return UserCredential(from: credentialCodable)
    }
}

public func BearerToken(_ token: String) -> String {
    return "Bearer " + token
}

public func BasicToken(_ token: String) -> String {
    return "Basic " + token
}

public extension URLRequest {
    public enum HeaderKey {
        public static let Authorization = "Authorization"
    }
}
