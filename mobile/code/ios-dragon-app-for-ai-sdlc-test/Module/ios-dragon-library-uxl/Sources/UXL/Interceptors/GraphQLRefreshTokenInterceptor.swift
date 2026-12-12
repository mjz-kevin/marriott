//
//  GraphQLRefreshTokenInterceptor.swift
//  UXL
//

import Foundation
import Apollo

/// Refreshes an expired access token before the request, and retries once on 401.
/// Header formatting stays on `GraphQLAuthKind`; this interceptor only reapplies a new token.
struct GraphQLRefreshTokenInterceptor: GraphQLInterceptor {
    /// Client-only retry-once marker on `GraphQLRequest.additionalHeaders`.
    /// Read, then removed before `next()` so `toURLRequest()` never copies it onto the wire.
    private static let retryMarkerHeader = "UXL-Unauthorized-Retry"

    let tokenRefresh: TokenRefresh
    let basicCredential: BasicCredential

    func intercept<Request: GraphQLRequest>(
        request: Request,
        next: @Sendable (Request) async -> InterceptorResultStream<Request>
    ) async throws -> InterceptorResultStream<Request> {
        let alreadyRetried = request.additionalHeaders[Self.retryMarkerHeader] != nil
        var requestToSend = try await requestWithFreshAccessToken(request)
        requestToSend.additionalHeaders[Self.retryMarkerHeader] = nil
        let outgoingRequest = requestToSend
        return await next(outgoingRequest).mapErrors { error in
            guard Self.isUnauthorized(error) else { throw error }
            // Android `DSAPRefreshAuthenticator`: retry once (`priorResponse != null`).
            guard !alreadyRetried else { throw error }

            let newAccessToken = try await accessTokenForRetry(outgoingRequest)

            var retryRequest = applyingAccessToken(
                newAccessToken,
                to: outgoingRequest
            )
            retryRequest.additionalHeaders[Self.retryMarkerHeader] = "1"
            throw RequestChain<Request>.Retry(request: retryRequest)
        }
    }
    
    /// Proactive refresh when the stored access token is already expired.
    /// Network failures keep the request going so a later 401 can still refresh.
    private func requestWithFreshAccessToken<Request: GraphQLRequest>(_ request: Request) async throws -> Request {
        guard let credential = try? await tokenRefresh.credentialManager.getCredentialCodable(),
              !credential.accessToken.isEmpty,
              credential.isAccessTokenExpired else {
            return request
        }
        
        do {
            try await tokenRefresh.handleRefresh()
            if let accessToken = try await storedAccessToken() {
                return applyingAccessToken(accessToken, to: request)
            }
        } catch {
            if try await tokenRefresh.credentialManager.getCredentialCodable() == nil {
                throw AuthError.noCredential
            }
        }
        return request
    }
    
    /// Reuse a token another caller already refreshed; otherwise refresh once.
    private func accessTokenForRetry<Request: GraphQLRequest>(_ request: Request) async throws -> String {
        if let storedToken = try await storedAccessToken(),
           !requestAlreadyUses(storedToken, request: request) {
            return storedToken
        }
        try await tokenRefresh.handleRefresh()
        guard let accessToken = try await storedAccessToken() else {
            throw AuthError.noCredential
        }
        return accessToken
    }

    private func storedAccessToken() async throws -> String? {
        let token = try await tokenRefresh.credentialManager.getAccessToken()
        guard let token, !token.isEmpty else { return nil }
        return token
    }
    
    private func requestAlreadyUses<Request: GraphQLRequest>(_ token: String, request: Request) -> Bool {
        switch GraphQLAuthKind(with: request.operation) {
        case .basicAuthOnlyOperation:
            return false
        case .twoTokenOperation, .normal:
            return request.additionalHeaders[URLRequest.HeaderKey.Authorization]
                == authorizationHeader(accessToken: token, for: request)
        }
    }
    
    private func applyingAccessToken<Request: GraphQLRequest>(_ accessToken: String, to request: Request) -> Request {
        var request = request
        request.additionalHeaders[URLRequest.HeaderKey.Authorization] = authorizationHeader(
            accessToken: accessToken,
            for: request
        )
        return request
    }
    
    private func authorizationHeader<Request: GraphQLRequest>(accessToken: String, for request: Request) -> String {
        GraphQLAuthKind(with: request.operation).authorizationHeader(
            accessToken: accessToken,
            basic: basicCredential.basicAuthHeader
        )
    }
    
    /// Apollo-chain 401s: transport `ResponseCodeError`, or body-401 already elevated by
    /// `UXLUnauthorizedBodyInterceptor`.
    private static func isUnauthorized(_ error: Error) -> Bool {
        if let responseError = error as? ResponseCodeInterceptor.ResponseCodeError {
            return responseError.response.statusCode == 401
        }
        return error is UXLUnauthorizedBodyError
    }
}
