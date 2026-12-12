//
//  EAPIAuthorizationInterceptor.swift
//  UXL
//

import Foundation

/// Stamps `Authorization` for REST. Does not refresh or retry.
struct EAPIAuthorizationInterceptor: EAPIInterceptor {
    let credentialManager: CredentialManager
    let basicCredential: BasicCredential
    
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        guard basicCredential.needsAuthHeader else { return request }
        var request = request
        request.setValue(
            GraphQLAuthKind.normal.authorizationHeader(
                accessToken: try await credentialManager.getAccessToken(),
                basic: basicCredential.basicAuthHeader
            ),
            forHTTPHeaderField: URLRequest.HeaderKey.Authorization
        )
        return request
    }
}
