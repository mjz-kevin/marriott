//
//  TokenRefresh.swift
//  UXL
//

import Foundation
import Apollo

enum RefreshOperationError: Error {
    case noServiceConfigured
    case refreshTokenInvalid
}

/// Coalesces access-token refresh, persists via `CredentialManager`, and signs out on backend `httpStatus >= 400`.
public actor TokenRefresh {
    let credentialManager: CredentialManager
    
    var apolloClient: ApolloClient?
    
    private var refreshingTask: Task<Void, Error>?
    
    public init(credentialManager: CredentialManager) {
        self.credentialManager = credentialManager
    }
    
    func setApolloClient(_ apolloClient: ApolloClient) {
        self.apolloClient = apolloClient
    }
    
    public func handleRefresh() async throws {
        if let existingTask = refreshingTask {
            try await existingTask.value
            return
        }
        
        // Assign the in-flight task before any `await` so concurrent callers join
        // this refresh instead of each issuing their own network request.
        let newTask = Task {
            guard var credentialCodable = try? await credentialManager.getCredentialCodable() else {
                throw AuthError.noCredential
            }
            credentialCodable.markAccessTokenExpired()
            await credentialManager.setCredential(credentialCodable)
            try await refreshCredentials(using: credentialCodable)
        }
        
        refreshingTask = newTask
        defer { refreshingTask = nil }
        try await newTask.value
    }

    private func refreshCredentials(using credential: CredentialCodable) async throws {
        guard let apolloClient else {
            throw RefreshOperationError.noServiceConfigured
        }
        
        let refreshTokenValue = credential.refreshToken
        let query = UXLGraph.IOSChinaRefreshAccessTokenQuery(
            input: UXLGraph.RefreshAccessTokenInput(
                grantType: "refresh_token",
                redirectUri: "https://www.marriott.com",
                refreshToken: refreshTokenValue
            )
        )
        
        let response: GraphQLResponse<UXLGraph.IOSChinaRefreshAccessTokenQuery>
        do {
            response = try await apolloClient.fetch(query: query, cachePolicy: .networkOnly)
        } catch {
            try await signOutIfBackendRejected(error)
            throw error
        }
        
        // Android `SignInBuilder`: GraphQL `hasError` is checked before accepting a new token.
        if response.shouldForceSignInAfterRefresh {
            await credentialManager.clearCredential()
            throw RefreshTokenError.expired
        }
        
        guard let payload = response.data?.refreshAccessToken,
              let accessToken = payload.accessToken,
              let expiresIn = payload.expiresIn else {
            // No replacement token. The access token was already marked expired above;
            // leaving that credential signed-in makes every later Bearer call refresh again.
            await credentialManager.clearCredential()
            throw RefreshTokenError.expired
        }
        
        var refreshed = credential
        refreshed.updateTokens(
            accessToken: accessToken,
            refreshToken: refreshTokenValue,
            expiresInSeconds: expiresIn
        )
        await credentialManager.setCredential(refreshed)
    }
    
    private func signOutIfBackendRejected(_ error: Error) async throws {
        guard let responseError = error as? ResponseCodeInterceptor.ResponseCodeError,
              responseError.response.statusCode >= 400 else {
            return
        }
        await credentialManager.clearCredential()
        throw RefreshTokenError.expired
    }
}

extension GraphQLError {
    /// Android `ApolloError.getHttpStatusCode()` reads `extensions.httpStatus`.
    var uxlHTTPStatus: Int? {
        httpStatus(fromGraphQLExtensions: extensions)
            ?? httpStatus(fromGraphQLExtensions: uxlExtensionsDictionary(self["extensions"]))
    }
}

/// Android `ApolloError.getHttpStatusCode()`: `extensions["httpStatus"] as? Int`.
func httpStatus(fromGraphQLExtensions extensions: [String: Any]?) -> Int? {
    guard let value = extensions?["httpStatus"] else { return nil }
    switch value {
    case let int as Int: return int
    case let int64 as Int64: return Int(int64)
    case let number as NSNumber: return number.intValue
    case let double as Double: return Int(double)
    case let string as String: return Int(string)
    default: return nil
    }
}

/// Apollo iOS stores extensions as `JSONObject`, which does not always cast to `[String: Any]`.
private func uxlExtensionsDictionary(_ value: Any?) -> [String: Any]? {
    switch value {
    case let object as [String: Any]:
        return object
    case let object as JSONObject:
        return object.reduce(into: [:]) { $0[$1.key] = $1.value }
    default:
        return nil
    }
}

extension GraphQLResponse where Operation == UXLGraph.IOSChinaRefreshAccessTokenQuery {
    var shouldForceSignInAfterRefresh: Bool {
        let errorStatuses = (errors ?? []).compactMap(\.uxlHTTPStatus)
        let payloadStatuses = data?.refreshAccessToken?.status?.compactMap { $0?.asResponseStatus?.httpStatus } ?? []
        return (errorStatuses + payloadStatuses).contains { $0 >= 400 }
    }
}
