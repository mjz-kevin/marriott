//
//  File.swift
//  UXL
//
//  Created by Alan Downs on 12/12/24.
//

import Foundation
@preconcurrency import Apollo
@preconcurrency import ApolloAPI

//class UXLInterceptorProvider: DefaultInterceptorProvider {
//    let basicCredential: BasicCredential
//    let credentialManager: CredentialManager
//    let store: ApolloStore
//    let client: URLSessionClient
//
//    let refreshOperation: ApolloCredentialRefreshOperation
//    
//    init(client: URLSessionClient = URLSessionClient(), store: ApolloStore, basicCredential: BasicCredential, credentialManager: CredentialManager, authProvider: GuestAuthProvider) {
//        self.credentialManager = credentialManager
//        self.store = store
//        self.client = client
//        self.basicCredential = basicCredential
//
//        self.refreshOperation = ApolloCredentialRefreshOperation(authProvider: authProvider, credentialManager: credentialManager)
//
//        super.init(client: client, store: store)
//    }
//    
//    override func interceptors<Operation>(for operation: Operation) -> [ApolloInterceptor] where Operation : GraphQLOperation {
//        return [
//            MaxRetryInterceptor(),
//            CacheReadInterceptor(store: self.store),
//            UniversalHeaderInterceptor(basicCredential: self.basicCredential), // <-- Traditional Header Adjustment
//            AuthorizationInterceptor(credentialManager: self.credentialManager, basicCredential: self.basicCredential),
//            RequestLoggingInterceptor(), // <-- Should be DEBUG only
//            OperationSignatureInterceptor(),
//            NetworkFetchInterceptor(client: self.client),
//            ResponseLoggingInterceptor(), // <-- Should be DEBUG only
//            MarriottAuthRequiredInterceptor(refreshService: refreshOperation),
//            ResponseCodeInterceptor(),
//            
//            JSONResponseParsingInterceptor(),
//            AutomaticPersistedQueryInterceptor(),
//            CacheWriteInterceptor(store: self.store)
//        ]
//        
//    }
//}
