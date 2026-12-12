//
//  AuthorizationInterceptor.swift
//  UXLHarnessApp
//
//  Created by Matt Shedlick on 10/24/2023.
//  Modified by Bain Kennedy on 12/10/2024.
//

import Foundation
import Apollo

extension GraphQLAuthKind {
    func authorizationHeader(accessToken: String?, basic: String) -> String {
        switch self {
        case .basicAuthOnlyOperation:
            return basic
        case .twoTokenOperation:
            guard let accessToken, !accessToken.isEmpty else { return basic }
            return basic + "," + BearerToken(accessToken)
        case .normal:
            guard let accessToken, !accessToken.isEmpty else { return basic }
            return BearerToken(accessToken)
        }
    }
}

/// Stamps `Authorization` for the operation. Does not refresh or retry.
struct GraphQLAuthorizationInterceptor: GraphQLInterceptor {
    let id: String = UUID().uuidString
    let credentialManager: CredentialManager
    let basicCredential: BasicCredential
    
    func intercept<Request: GraphQLRequest>(
        request: Request,
        next: @Sendable (Request) async -> InterceptorResultStream<Request>
    ) async throws -> InterceptorResultStream<Request> {
        var mutatedRequest = request
        mutatedRequest.addHeader(
            name: URLRequest.HeaderKey.Authorization,
            value: try await authorizationHeader(for: request.operation)
        )
        return await next(mutatedRequest)
    }
    
    private func authorizationHeader(for operation: any GraphQLOperation) async throws -> String {
        GraphQLAuthKind(with: operation).authorizationHeader(
            accessToken: try await credentialManager.getAccessToken(),
            basic: basicCredential.basicAuthHeader
        )
    }
}
