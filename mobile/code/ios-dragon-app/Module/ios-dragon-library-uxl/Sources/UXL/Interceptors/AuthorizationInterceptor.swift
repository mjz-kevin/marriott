//
//  UniversalHeaderInterceptor.swift
//  UXLHarnessApp
//
//  Created by Matt Shedlick on 10/24/2023.
//  Modified by Bain Kennedy on 12/10/2024.
//

import Foundation
import Apollo

enum OperationType {
    case normal
    case basicAuthOnlyOperation
    case twoTokenOperation
    
    init(with operation: any GraphQLOperation) {
        let type = type(of: operation)
        
        if type is any BasicAuthOnlyOperation.Type {
            self = .basicAuthOnlyOperation
        } else if type is any GuestAuthOperation.Type {
            self = .basicAuthOnlyOperation
        } else if type is any TwoTokenOperation.Type {
            self = .twoTokenOperation
        } else {
            self = .normal
        }
    }
    
}

struct GraphQLAuthorizationInterceptor: GraphQLInterceptor {
    let id: String = UUID().uuidString
    let credentialManager: CredentialManager
    let basicCredential: BasicCredential
    
    func intercept<Request: GraphQLRequest>(request: Request, next: @Sendable (Request) async -> InterceptorResultStream<Request>) async throws -> InterceptorResultStream<Request> {
        
        let operationType: OperationType = OperationType(with: request.operation)

        let authHeaderValue = try await self.authorizationToken(for: operationType)
        
        var mutatedRequest = request
        mutatedRequest.addHeader(name: URLRequest.HeaderKey.Authorization, value: authHeaderValue)
        
        return await next(mutatedRequest)
    }
    
    func authorizationToken(for operationType: OperationType) async throws -> String {
        guard let accessToken = try await self.credentialManager.getAccessToken() else {
            return basicCredential.basicAuthHeader
        }
        
        switch operationType {
        case .basicAuthOnlyOperation:
            return basicCredential.basicAuthHeader
        case .twoTokenOperation:
            return "\(basicCredential.basicAuthHeader)," + BearerToken(accessToken)
        default:
            return BearerToken(accessToken)
        }
    }
}

struct GraphQLRefreshTokenInterceptor: GraphQLInterceptor {
    let refreshCredentialActor: ApolloCredentialRefreshOperation
    
    func intercept<Request: GraphQLRequest>(request: Request, next: @Sendable (Request) async -> InterceptorResultStream<Request>) async throws -> InterceptorResultStream<Request> {
        return await next(request)
            .mapErrors { error in
                if let responseError = error as? ResponseCodeInterceptor.ResponseCodeError, responseError.response.statusCode == 401 {
                    /// Mitigation: before calling `handleRefresh()`, compare the token sent on the failing request
                    /// with the current credential. If another request already refreshed, retry with the stored
                    /// token instead of issuing another refresh.
                    let accessToken: String
                    if let token = try await refreshCredentialActor.credentialManager.getCredentialCodable()?.accessToken,
                          request.additionalHeaders[URLRequest.HeaderKey.Authorization] != BearerToken(token) {
                        accessToken = token
                    } else {
                        accessToken = try await refreshCredentialActor.handleRefresh().accessToken
                    }
                    
                    var refreshedRequest = request
                    refreshedRequest.additionalHeaders[URLRequest.HeaderKey.Authorization] = BearerToken(accessToken)
                    throw RequestChain<Request>.Retry(request: refreshedRequest)
                }
                
                throw error
            }
    }
}
