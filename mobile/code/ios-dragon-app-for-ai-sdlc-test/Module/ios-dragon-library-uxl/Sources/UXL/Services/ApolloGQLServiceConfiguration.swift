//
//  ApolloGQLServiceConfiguration.swift
//  UXL
//
//  Created by Bain Kennedy on 10/17/25.
//

import Foundation
import Apollo
import MarriottKeys


public enum ApolloGQLServiceConfigErrors: Error {
    case missingValue(name: String)
}

/// Represents required global configuration settings for an ApolloGQLService
public struct ApolloGQLServiceConfiguration: Sendable {
    public let url: String
    public let basicCredential: BasicCredential
    
    let sessionConfiguration: URLSessionConfiguration
    
    
    public let httpInterceptors: [any UXLHTTPInterceptor.Type]?
    public let eapiInterceptors: [EAPIInterceptor]?

    /// Instantiates a configuration
    /// - Parameters:
    ///   - url: Service URL for the GraphQL client
    ///   - clientId: The Client ID to connect
    ///   - clientSecret: The Client Secret to connect to UXL
    public init(url: String,
                clientId: String,
                clientSecret: String,
                httpInterceptors: [any UXLHTTPInterceptor.Type]? = nil,
                eapiInterceptors: [EAPIInterceptor]? = nil) {
        self.url = url
        self.basicCredential = BasicCredential(clientId: clientId, clientSecret: clientSecret)
        self.sessionConfiguration = URLSessionConfiguration.ephemeral
        
        self.httpInterceptors = httpInterceptors
        self.eapiInterceptors = eapiInterceptors
    }
    
    private init(url: String,
                 basicCredential: BasicCredential,
                 httpInterceptors: [any UXLHTTPInterceptor.Type]? = nil,
                 eapiInterceptors: [EAPIInterceptor]? = nil) {
        self.url = url
        self.basicCredential = basicCredential
        self.sessionConfiguration = URLSessionConfiguration.ephemeral
        
        self.httpInterceptors = httpInterceptors
        self.eapiInterceptors = eapiInterceptors
    }
}

// MARK: - Intialization use case
public extension ApolloGQLServiceConfiguration {
    static func appConfig(keys: any Keys, httpInterceptors: [any UXLHTTPInterceptor.Type]? = nil, eapiInterceptors: [EAPIInterceptor]? = nil) -> Self {
        return .init(
            url: keys.baseUrl,
            basicCredential: BasicCredential(
                clientId: keys.apiClientId,
                clientSecret: keys.apiClientSecret
            ),
            httpInterceptors: httpInterceptors,
            eapiInterceptors: eapiInterceptors
        )
    }
    
    func copyConfig(url: String? = nil, credential: BasicCredential? = nil, urlAppend: String? = nil, httpInterceptors: [any UXLHTTPInterceptor.Type]? = nil, eapiInterceptors: [EAPIInterceptor]? = nil) -> Self {
        let baseUrl = url ?? self.url
        let finalUrl = baseUrl + (urlAppend ?? "")
        return ApolloGQLServiceConfiguration(url: finalUrl, basicCredential: credential ?? self.basicCredential, httpInterceptors: httpInterceptors, eapiInterceptors: eapiInterceptors)
    }
}


// MARK: - Example quick config.
public extension ApolloGQLServiceConfiguration {
#if DEBUG
    static var tst1Environment: ApolloGQLServiceConfiguration {
        ApolloGQLServiceConfiguration.appConfig(keys: MarriottKeys.APIKeys.tst1)
    }
#endif
    
    static var securityQAEnviroment: ApolloGQLServiceConfiguration {
        .init(
            url: "https://qamobile.marriott.com.cn",
            clientId: "",
            clientSecret: ""
        )
    }
    
    static var securityProdEnviroment: ApolloGQLServiceConfiguration {
        .init(
            url: "https://mobile.marriott.com.cn",
            clientId: "",
            clientSecret: ""
        )
    }
}
