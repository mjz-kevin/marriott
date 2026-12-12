//
//  Untitled.swift
//  UXL
//
//  Created by Bain Kennedy on 10/14/25.
//

import Apollo

struct UXLApolloV2InterceptorProvider: InterceptorProvider {
    let credentialManager: CredentialManager
    let basicCredential: BasicCredential
    let tokenRefresh: TokenRefresh?
    let highRiskTransactionHandler: HighRiskTransactionHandler?
    /// Additional HTTPInterceptor types to be instantiated per operation
    let httpInterceptorTypes: [UXLHTTPInterceptor.Type]
    
    
    let bookingMigrationRepo = DTTMigrationStatusRepository()
    let tripsMigrationRepo = DTTMigrationStatusRepository()
    
    init(
        credentialManager: CredentialManager,
        basicCredential: BasicCredential,
        tokenRefresh: TokenRefresh?,
        highRiskTransactionHandler: HighRiskTransactionHandler?,
        httpInterceptorTypes: [UXLHTTPInterceptor.Type] = []
    ) {
        self.credentialManager = credentialManager
        self.basicCredential = basicCredential
        self.tokenRefresh = tokenRefresh
        self.highRiskTransactionHandler = highRiskTransactionHandler
        self.httpInterceptorTypes = httpInterceptorTypes
    }
    
    func graphQLInterceptors<Operation>(for operation: Operation) -> [any GraphQLInterceptor] where Operation : GraphQLOperation {
        var interceptors = DefaultInterceptorProvider.shared.graphQLInterceptors(for: operation) + [
            GraphQLLoggingInterceptor(),
            UniversalHeaderInterceptor(),
            OperationSignatureInterceptor(appNameProvider: { basicCredential.clientId }),
            GraphQLAuthorizationInterceptor(credentialManager: credentialManager, basicCredential: basicCredential),
            HighRiskTransactionInterceptor(fallbackHandler: highRiskTransactionHandler)
        ]

        // GuestAuth is Basic-only and is the refresh mutation itself.
        if let tokenRefresh, !(operation is any GuestAuthOperation) {
            interceptors.append(GraphQLRefreshTokenInterceptor(
                tokenRefresh: tokenRefresh,
                basicCredential: basicCredential
            ))
        }
        return interceptors
    }
    
    func cacheInterceptor<Operation>(for operation: Operation) -> any CacheInterceptor where Operation : GraphQLOperation {
        return DefaultInterceptorProvider.shared.cacheInterceptor(for: operation)
    }
    
    func httpInterceptors<Operation>(for operation: Operation) -> [any HTTPInterceptor] where Operation : GraphQLOperation {
        var interceptors = DefaultInterceptorProvider.shared.httpInterceptors(for: operation)
        // Instantiate any additional HTTP interceptors for this operation
        for type in httpInterceptorTypes {
            let interceptor = type.init()
            interceptors.append(interceptor)
        }
        
        if operation is any UXLBookingOperation {
            interceptors.append(UXLDTTMigrationStatusInterceptor(repo: bookingMigrationRepo))
        } else if operation is any UXLTripsOperation {
            interceptors.append(UXLDTTMigrationStatusInterceptor(repo: tripsMigrationRepo))
        }
        
        if !(operation is any GuestAuthOperation) {
            interceptors.append(UXLUnauthorizedBodyInterceptor())
        }
        
        return interceptors
    }
}

/// to extend the constructor beyond.
public protocol UXLHTTPInterceptor: HTTPInterceptor {
    init()
}
