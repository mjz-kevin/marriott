//
//  InterceptorConfigTests.swift
//  UXL
//
//  Created by Bain Kennedy on 1/2/25.
//

import Testing

@testable import UXL




struct InterceptorConfigTests {
    
    let clientId = "testConfigureId"
    let clientSecret = "testConfigureSecret"
    
    
    
    @Test
    func configureApolloWrapper() throws {
        let config = ApolloGQLServiceConfiguration(url: "https://graphql.example.com",
                                                   clientId: clientId,
                                                   clientSecret: clientSecret)
        
        let baseCredential = config.basicCredential
        
        #expect(baseCredential.basicAuthHeader == "mockAuthHeader")
    }
    
    @Test func operationTypeBuildsAuthorizationHeaderWithoutScanning() {
        let basic = "Basic abc"
        
        #expect(GraphQLAuthKind.normal.authorizationHeader(accessToken: "new", basic: basic) == "Bearer new")
        #expect(GraphQLAuthKind.normal.authorizationHeader(accessToken: nil, basic: basic) == basic)
        #expect(GraphQLAuthKind.basicAuthOnlyOperation.authorizationHeader(accessToken: "new", basic: basic) == basic)
        #expect(
            GraphQLAuthKind.twoTokenOperation.authorizationHeader(accessToken: "new", basic: basic)
            == "Basic abc,Bearer new"
        )
        #expect(GraphQLAuthKind.twoTokenOperation.authorizationHeader(accessToken: nil, basic: basic) == basic)
    }
}


//public struct ApolloGQLServiceConfiguration: Sendable {
//    let url: String
//    let basicCredential: BasicCredential
//    let globalCachePolicy: CachePolicy
//    let globalQueue: DispatchQueue
//    
//    /// Instantiates a configuration
//    /// - Parameters:
//    ///   - url: Service URL for the GraphQL client
//    ///   - globalCachePolicy: Global cache policy - can be overridden per request
//    ///   - globalQueue: Queue for GraphQL client to utilize - can be overridden per request
//    public init(url: String, clientId: String, clientSecret: String, globalCachePolicy: CachePolicy, globalQueue: DispatchQueue = .global(qos: .background)) {
//        self.url = url
//        self.basicCredential = BasicCredential(clientId: clientId, clientSecret: clientSecret)
//        self.globalCachePolicy = globalCachePolicy
//        self.globalQueue = globalQueue
//    }
//}

