//
//  EAPIRefreshTokenInterceptor.swift
//  UXL
//

import Foundation

/// REST counterpart of `GraphQLRefreshTokenInterceptor`: refresh if expired, retry once on 401.
struct EAPIRefreshTokenInterceptor: EAPIInterceptor {
    /// Client-only retry-once marker. `EAPIService` strips it before `URLSession` send.
    static let retryMarkerHeader = "UXL-Unauthorized-Retry"
    
    let tokenRefresh: TokenRefresh
    let credentialManager: CredentialManager
    let basicCredential: BasicCredential
    
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        guard basicCredential.needsAuthHeader else { return request }
        guard let credential = try? await credentialManager.getCredentialCodable(),
              !credential.accessToken.isEmpty,
              credential.isAccessTokenExpired else {
            return request
        }
        
        try? await tokenRefresh.handleRefresh()
        return await applyingAccessToken(to: request)
    }
    
    func interceptResponse(
        request: URLRequest,
        response: HTTPURLResponse,
        data: Data,
        retryWith: @Sendable (URLRequest) async throws -> (Data, HTTPURLResponse)
    ) async throws -> (Data, HTTPURLResponse) {
        let alreadyRetried = request.value(forHTTPHeaderField: Self.retryMarkerHeader) != nil
        let hasBearer = request.value(forHTTPHeaderField: URLRequest.HeaderKey.Authorization)?.contains("Bearer") == true
        guard !alreadyRetried,
              hasBearer,
              UXLUnauthorized.matches(statusCode: response.statusCode, data: data) else {
            return (data, response)
        }
        
        do {
            try await tokenRefresh.handleRefresh()
        } catch {
            return (data, response)
        }
        
        var retryRequest = await applyingAccessToken(to: request)
        retryRequest.setValue("1", forHTTPHeaderField: Self.retryMarkerHeader)
        return try await retryWith(retryRequest)
    }
    
    private func applyingAccessToken(to request: URLRequest) async -> URLRequest {
        var request = request
        request.setValue(
            GraphQLAuthKind.normal.authorizationHeader(
                accessToken: try? await credentialManager.getAccessToken(),
                basic: basicCredential.basicAuthHeader
            ),
            forHTTPHeaderField: URLRequest.HeaderKey.Authorization
        )
        return request
    }
}
