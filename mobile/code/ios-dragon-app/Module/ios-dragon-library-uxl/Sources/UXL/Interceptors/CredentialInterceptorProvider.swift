//
//  CredentialInterceptorProvider.swift
//  UXL
//
//  Created by James Kennedy on 1/9/25.
//

import Foundation
import Apollo

//class CredentialInterceptorProvider: DefaultInterceptorProvider {
//    private let client: URLSessionClient
//    private let basicCredential: BasicCredential
//    
//    
//    private let urlSessionClient: URLSessionClient = {
//       let sessionClient = URLSessionClient()
//        
//        let sessionConfig = URLSessionConfiguration.default
//        sessionConfig.httpAdditionalHeaders = [:]
//        
//        return sessionClient
//    }()
//    
//    init(client: URLSessionClient = URLSessionClient(), store: ApolloStore, basicCredential: BasicCredential) {
//        self.client = client
//        self.basicCredential = basicCredential
//        
//        super.init(client: urlSessionClient, store: store)
//    }
//    
//    override func interceptors<Operation>(for operation: Operation) -> [ApolloInterceptor] where Operation : GraphQLOperation {
//        // Get the default interceptors
//        return [
//            MaxRetryInterceptor(),
//            RequestLoggingInterceptor(),
//            UniversalHeaderInterceptor(basicCredential: basicCredential),
//            OperationSignatureInterceptor(),
//            NetworkFetchInterceptor(client: client),
//            ResponseLoggingInterceptor(),
//            ResponseCodeInterceptor(),
//            JSONResponseParsingInterceptor(),
//        ]
//    }
//}



// These properties will remain the same throughout the life of the `InterceptorProvider`, even though they
// will be handed to different interceptors.
//private let store: ApolloStore
//private let client: URLSessionClient
//
//init(store: ApolloStore, client: URLSessionClient) {
//  self.store = store
//  self.client = client
//}
//
//func interceptors<Operation: GraphQLOperation>(for operation: Operation) -> [ApolloInterceptor] {
//  return [
//    MaxRetryInterceptor(),
//    CacheReadInterceptor(store: self.store),
//    UserManagementInterceptor(),
//    RequestLoggingInterceptor(),
//    NetworkFetchInterceptor(client: self.client),
//    ResponseLoggingInterceptor(),
//    ResponseCodeInterceptor(),
//    JSONResponseParsingInterceptor(),
//    AutomaticPersistedQueryInterceptor(),
//    CacheWriteInterceptor(store: self.store)
//  ]
//}


