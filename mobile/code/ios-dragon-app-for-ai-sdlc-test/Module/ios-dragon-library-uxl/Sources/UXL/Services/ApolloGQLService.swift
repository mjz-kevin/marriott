//
//  ApolloGQLService.swift
//  UXL
//
//  Created by Alan Downs on 11/12/24.
//

import Foundation
import Apollo
import ApolloAPI
import ApolloSQLite
import Combine
import Common

/// Apollo GraphQL implementation of GraphQLService
/// unchecked sendable for now, but to feel good about, we'd need to be as stateless as possible which doesn't seem too difficult
/// I think we need to make a change to how ApolloGQLService get initialized
public class ApolloGQLService: GraphQLProvider, @unchecked Sendable {

    private static let legacyDiskCacheClearedKey = "apollo_disk_cache_cleared_v1"

    let configuration: ApolloGQLServiceConfiguration
    let credentialManager: CredentialManager
    let apolloClient: ApolloClient
    let eapiClient: EAPIService
    let securityClient: EAPIService
    public let tokenRefresh: TokenRefresh
    
    public init(configuration: ApolloGQLServiceConfiguration,
                credentialManager: CredentialManager,
                highRiskTransactionHandler: HighRiskTransactionHandler? = nil) throws {
        guard configuration.url.isValidURL else { throw GraphQLServiceError.invalidURL }
        guard let url = URL(string: configuration.url) else { throw GraphQLServiceError.invalidURL }
        
        self.configuration = configuration
        self.credentialManager = credentialManager
        
        let tokenRefresh = TokenRefresh(credentialManager: credentialManager)
        self.tokenRefresh = tokenRefresh
        
        self.apolloClient = try Self.makeApolloClient(
            url: url,
            configuration: configuration,
            credentialManager: credentialManager,
            tokenRefresh: tokenRefresh,
            highRiskTransactionHandler: highRiskTransactionHandler
        )
        
        (self.eapiClient, self.securityClient) = try Self.makeEAPIClients(
            configuration: configuration,
            credentialManager: credentialManager,
            tokenRefresh: tokenRefresh
        )
    }
    
    /// Clears the existing Apollo disk cache once after users upgrade.
    public func clearLegacyDiskCacheIfNeeded() {
        Task(priority: .utility) { [apolloClient] in
            let defaults = UserDefaults.standard
            guard !defaults.bool(forKey: Self.legacyDiskCacheClearedKey) else { return }

            do {
                try await apolloClient.clearCache()
                defaults.set(true, forKey: Self.legacyDiskCacheClearedKey)
            } catch {
                Log.error("Failed to clear legacy Apollo disk cache: \(error)")
            }
        }
    }

    // MARK: - Private Factory Methods

    private static func makeNormalizedCache() -> NormalizedCache {
        do {
            let documentsPath = try FileManager.default.url(
                for: .cachesDirectory, in: .userDomainMask,
                appropriateFor: nil, create: true
            )
            let fileUrl = documentsPath.appendingPathComponent("apollo_cache.sqlite")
            return try SQLiteNormalizedCache(fileURL: fileUrl, shouldVacuumOnClear: true)
        } catch {
            print("SQLiteNormalizedCache init failed, retrying with recovery: \(error)")
            return makeNormalizedCacheWithRecovery()
        }
    }
    
    private static func makeNormalizedCacheWithRecovery() -> NormalizedCache {
        guard let documentsPath = try? FileManager.default.url(
            for: .cachesDirectory, in: .userDomainMask,
            appropriateFor: nil, create: false
        ) else {
            print("Failed to get cache directory, falling back to InMemoryNormalizedCache")
            return InMemoryNormalizedCache()
        }
        
        let fileUrl = documentsPath.appendingPathComponent("apollo_cache.sqlite")
        try? FileManager.default.removeItem(at: fileUrl)
        
        do {
            return try SQLiteNormalizedCache(fileURL: fileUrl, shouldVacuumOnClear: true)
        } catch {
            print("SQLiteNormalizedCache init failed after recovery, falling back to InMemoryNormalizedCache: \(error)")
            return InMemoryNormalizedCache()
        }
    }

    private static func makeApolloClient(
        url: URL,
        configuration: ApolloGQLServiceConfiguration,
        credentialManager: CredentialManager,
        tokenRefresh: TokenRefresh,
        highRiskTransactionHandler: HighRiskTransactionHandler?
    ) throws -> ApolloClient {
        let store = ApolloStore(cache: makeNormalizedCache())
        
        let interceptorProvider = UXLApolloV2InterceptorProvider(
            credentialManager: credentialManager,
            basicCredential: configuration.basicCredential,
            tokenRefresh: tokenRefresh,
            highRiskTransactionHandler: highRiskTransactionHandler,
            httpInterceptorTypes: configuration.httpInterceptors ?? []
        )
        
        let transport = RequestChainNetworkTransport(
            urlSession: URLSession.shared,
            interceptorProvider: interceptorProvider,
            store: store,
            endpointURL: url
        )
        
        let client = ApolloClient(
            networkTransport: transport,
            store: store,
            defaultRequestConfiguration: RequestConfiguration(writeResultsToCache: false)
        )
        
        Task {
            await tokenRefresh.setApolloClient(client)
        }
        
        return client
    }
    
    private static func makeEAPIClients(
        configuration: ApolloGQLServiceConfiguration,
        credentialManager: CredentialManager,
        tokenRefresh: TokenRefresh
    ) throws -> (eapi: EAPIService, security: EAPIService) {
        do {
            let eapiService = try EAPIService(
                graphURL: configuration.url,
                interceptors: Self.eapiInterceptors(
                    configuration: configuration,
                    basicCredential: configuration.basicCredential,
                    credentialManager: credentialManager,
                    tokenRefresh: tokenRefresh
                )
            )
            
#if DEBUG
            let securityConfig = ApolloGQLServiceConfiguration.securityQAEnviroment
#else
            let securityConfig = ApolloGQLServiceConfiguration.securityProdEnviroment
#endif
            
            let securityService = try EAPIService(
                graphURL: securityConfig.url,
                interceptors: Self.eapiInterceptors(
                    configuration: configuration,
                    basicCredential: securityConfig.basicCredential,
                    credentialManager: credentialManager,
                    tokenRefresh: tokenRefresh
                )
            )
            
            return (eapiService, securityService)
        } catch {
            print("EAPIService setup failed: \(error)")
            throw GraphQLServiceError.sdkError
        }
    }
    
    /// Auth/refresh first so app interceptors such as `EAPIBasicAuthOnlyInterceptor` can still override Authorization.
    private static func eapiInterceptors(
        configuration: ApolloGQLServiceConfiguration,
        basicCredential: BasicCredential,
        credentialManager: CredentialManager,
        tokenRefresh: TokenRefresh
    ) -> [EAPIInterceptor] {
        var interceptors: [EAPIInterceptor] = []
        if basicCredential.needsAuthHeader {
            interceptors.append(EAPIAuthorizationInterceptor(
                credentialManager: credentialManager,
                basicCredential: basicCredential
            ))
            interceptors.append(EAPIRefreshTokenInterceptor(
                tokenRefresh: tokenRefresh,
                credentialManager: credentialManager,
                basicCredential: basicCredential
            ))
        }
        interceptors.append(contentsOf: configuration.eapiInterceptors ?? [])
        return interceptors
    }
}

extension ApolloGQLService: ApolloAsync {
    
    
    public func fetch<Query>(query: Query, cachePolicy: Apollo.CachePolicy.Query.SingleResponse?, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Query> where Query : ApolloAPI.GraphQLQuery {
        let fetchResults = try apolloClient.fetch(query: query, fetchBehavior: cachePolicy?.toFetchBehavior() ?? .NetworkOnly, requestConfiguration: requestConfiguration)
        
        for try await result in fetchResults {
            return result
        }
        
        throw GraphQLServiceError.responseDataMissing
    }
    
    public func fetchStream<Query>(query: Query) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        return try apolloClient.fetch(query: query, fetchBehavior: .NetworkOnly)
    }

    public func fetchStream<Query>(query: Query, fetchBehavior: FetchBehavior) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        return try apolloClient.fetch(query: query, fetchBehavior: fetchBehavior)
    }
    
    public func perform<Mutation: GraphQLMutation>(mutation: Mutation, requestConfiguration: Apollo.RequestConfiguration?) async throws -> GraphQLResponse<Mutation> where Mutation.ResponseFormat == SingleResponseFormat {
        let result = try await apolloClient.perform(mutation: mutation, requestConfiguration: requestConfiguration)
        
        return result
    }
    
    
    
    public func fetchStream<Query>(
        query: Query
    ) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query: ApolloAPI.GraphQLQuery, Query.ResponseFormat == SingleResponseFormat {
        AsyncThrowingStream { continuation in
            Task {
                do {
                    let response = try await apolloClient.fetch(query: query)
                    continuation.yield(response)
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }
    
}

extension ApolloGQLService: RestAsync {
    public func request<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String : String]? = nil, cachePolicy: NSURLRequest.CachePolicy) async -> Result<RES, EAPIError> {
        return await eapiClient.request(method: method, path: path, headers: headers, params: params, cachePolicy: cachePolicy)
    }
    
    public func request<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?, body: REQ?) async -> Result<RES, EAPIError> {
        return await eapiClient.request(method: method, path: path, headers: headers, params: params, body: body)
    }
    
    public func requestSecurity<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?) async -> Result<RES, EAPIError> {
        return await securityClient.requestSecurity(method: method, path: path, headers: headers, params: params)
    }
    
    public func requestSecurity<REQ, RES>(method: HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, body: REQ?) async -> Result<RES, EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        return await securityClient.requestSecurity(method: method, path: path, headers: headers, params: params, body: body)
    }
}

extension String {
    public var isValidURL: Bool {
        let regex = "http[s]?://(([^/:.[:space:]]+(.[^/:.[:space:]]+)*)|([0-9](.[0-9]{3})))(:[0-9]+)?((/[^?#[:space:]]+)([^#[:space:]]+)?(#.+)?)?"
        let test = NSPredicate(format:"SELF MATCHES %@", regex)
        let result = test.evaluate(with: self)
        return result
    }
}

// Note: SendableQuery and SendableMutation wrappers removed - no longer needed with Apollo 2.0
// Apollo 2.0 types are already Sendable-compliant


public struct LoggingHighRiskTransactionHandler: HighRiskTransactionHandler {

    public init() {}

    public func handleElevatedTokenRequired( _ errorData: ElevatedTokenErrorData) async throws {
    
        UXLUtility.log("[HRT] Elevated token required:")
        UXLUtility.log("  Session ID: \(errorData.sessionId ?? "nil")")
        UXLUtility.log("  Email: \(errorData.emailAddress ?? "nil")")
        UXLUtility.log("  MFA Options: \(errorData.mfaOptions)")
        UXLUtility.log("  Phones: \(errorData.phones.count)")

        for (index, phone) in errorData.phones.enumerated() {
            print("  Phone \(index + 1): \(phone.number?.phoneNumber ?? "nil") (\(phone.type ?? "unknown"))")
        }

        UXLUtility.log("[HRT] Use tokenProvider to complete MFA flow if needed")
    }
}
