//
//  ApolloCredentialRefreshOperation.swift
//  UXL
//
//  Created by James Kennedy on 1/17/25.
//

import Foundation
import Apollo


enum RefreshOperationError: Error {
    case noServiceConfigured
    case refreshTokenInvalid
}

actor ApolloCredentialRefreshOperation {
    let credentialManager: CredentialManager
    
    var apolloClient: ApolloClient?
    
    private var isRefreshing: Bool = false
    private var refreshingTask: Task<CredentialCodable, Error>?
    
    init(credentialManager: CredentialManager) {
        self.credentialManager = credentialManager
    }
    
    func setApolloClient(_ apolloClient: ApolloClient) {
        self.apolloClient = apolloClient
    }
    
    @discardableResult
    func handleRefresh() async throws -> CredentialCodable {
        // If there's already a task in progress, wait for it
        if let existingTask = refreshingTask {
            return try await existingTask.value
        }
        
        let newTask = Task {
            // No task in progress, create a new one
            guard let credentialCodable = try? await credentialManager.getCredentialCodable() else {
                throw AuthError.noCredential
            }
            
            let newCodable = try await refreshGuestCredentials(with: credentialCodable)
            await credentialManager.setCredential(newCodable)
            return newCodable
        }
        
        self.refreshingTask = newTask
        
        // Execute the task and ensure cleanup happens regardless of success/failure
        defer { self.refreshingTask = nil }
        return try await newTask.value
    }

    public func refreshGuestCredentials(with credential: CredentialCodable) async throws -> CredentialCodable {
        guard let apolloClient else {
            throw RefreshOperationError.noServiceConfigured
        }
        
        let refreshTokenValue = credential.refreshToken
        let refreshTokenInput = UXLGraph.RefreshAccessTokenInput(grantType: "refresh_token",
                                                                 redirectUri: "https://www.marriott.com",
                                                                 refreshToken: refreshTokenValue)
        let refreshTokenQuery = UXLGraph.IOSChinaRefreshAccessTokenQuery(input: refreshTokenInput)
        let response = try await apolloClient.fetch(query: refreshTokenQuery, cachePolicy: .networkOnly)
        
        guard let refreshToken = response.data?.refreshAccessToken,
              let accessToken = refreshToken.accessToken,
              let expiresIn = refreshToken.expiresIn else {
            // will trigger the access token expire while the refresh token api return inactive and status 400
            // clear credential here to trigger sign out
            if let status = response.data?.refreshAccessToken?.status?.first??.asResponseStatus,
               status.code == "INACTIVE_USER_ERROR", status.httpStatus == 400 {
                await credentialManager.clearCredential()
                throw RefreshTokenError.expired
            } else {
                throw RefreshTokenError.invalid
            }
        }
        
        let expiresInDateInterval = Date().addingTimeInterval(TimeInterval(expiresIn)).timeIntervalSinceReferenceDate
        let newCredentialCodable: CredentialCodable = .init(
            customerId: credential.customerId,
            alternateCustomerId: credential.alternateCustomerId,
            maskedSecuredCode: credential.maskedSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshTokenValue,
            expireTime: expiresInDateInterval
        )
        return newCredentialCodable
    }
}
