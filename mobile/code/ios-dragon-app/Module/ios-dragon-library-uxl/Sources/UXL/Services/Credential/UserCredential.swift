//
//  UserCredential.swift
//  UXL
//
//  Created by James Kennedy on 1/7/25.
//

import Foundation

enum UserCredentialState {
    case unknown // this is the state when creating from keychain <we could either refresh or try the call and hope for the best (maybe check expiresIn?)
    case loggedIn // this is when all is normal
    case refreshing // this occurs when refreshing the token
    case invalidated // This occurs when the access token is invalid but the refresh token could still be good
    case loggedOut // This one should go away as the Credential should just be no more.
    case expired // This occurs when the refresh token has expired, this might be the logged out going away state
}

/// UserCredential
actor UserCredential {
    let customerId: String
    let alternateCustomerId: String
    let maskedSecuredCode: Data?
    var accessToken: String
    var refreshToken: String
    
    var expireTime: TimeInterval
    
    var state: UserCredentialState = .unknown
    
    init(customerId: String, alternateCustomerId: String, maskedSecuredCode: Data?, accessToken: String, refreshToken: String, expiresInSeconds: TimeInterval) {
        self.customerId = customerId
        self.alternateCustomerId = alternateCustomerId
        self.maskedSecuredCode = maskedSecuredCode
        self.accessToken = accessToken
        self.refreshToken = refreshToken
        
        self.expireTime = Date.timeIntervalSinceReferenceDate + expiresInSeconds
        self.state = .loggedIn
    }
    
    /// This should be called from the Credential Service when initializing and creating Credential from a Keychain Codable
    init(from: CredentialCodable) {
        self.customerId = from.customerId
        self.alternateCustomerId = from.alternateCustomerId
        self.maskedSecuredCode = from.maskedSecuredCode
        self.accessToken = from.accessToken
        self.refreshToken = from.refreshToken
        self.expireTime = from.expireTime
        
        self.state = .unknown
    }
    
    /// This should be called after receiving a refresh token value, the credential service should then create a new codable from it.
    func refreshTokenValues(accessToken: String, refreshToken: String, expiresIn: TimeInterval) {
        self.accessToken = accessToken
        self.refreshToken = refreshToken
        self.expireTime = expiresIn
        self.state = .loggedIn
    }
    
    /// Returns the Current State and Access Token
    func currentStateAndAccessToken() -> (UserCredentialState, String) {
        return (state, accessToken)
    }
    
    func currentCodable() -> CredentialCodable {
        CredentialCodable(customerId: customerId,
                          alternateCustomerId: alternateCustomerId,
                          maskedSecuredCode: maskedSecuredCode,
                          accessToken: accessToken,
                          refreshToken: refreshToken,
                          expireTime: expireTime)
    }
    
    var hasTokenExpired: Bool {
        return expireTime > Date.timeIntervalSinceReferenceDate
    }
    
}
