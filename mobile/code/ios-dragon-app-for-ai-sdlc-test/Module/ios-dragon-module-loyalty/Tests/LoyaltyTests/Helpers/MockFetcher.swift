//
//  MockApolloFetcher.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/3/25.
//

@testable import UXL
import Apollo
import Foundation
import ApolloTestSupport
import ApolloExtensions
import Testing


struct MockEAPIItem: Sendable, Hashable {
    var method: HTTPMethod = .GET
    var path: String
    
}

struct MockFetcher: FetcherAsync {
    func request<REQ, RES>(method: UXL.HTTPMethod, path: String, params: [String : String]?, body: REQ?) async -> Result<RES, UXL.EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        .failure(.requestFailed)
    }
    
    
    private var queryURLMap: [String: URL] = [:]
    
    private var eapiURLMap: [MockEAPIItem: URL] = [:]
    
    init(queryURLMap: [String: URL] = [:], eapiURLMap: [MockEAPIItem: URL] = [:]) {
        self.queryURLMap = queryURLMap
        self.eapiURLMap = eapiURLMap
    }
    
    func request<RES: Codable>(method: HTTPMethod, path: String, params: [String : String]? = nil) async -> Result<RES, EAPIError> {
        let emptyBody: EmptyBody? = nil
            
        return await request(method: method, path: path, params: params, body: emptyBody)
    }
    
    func request<REQ: Codable & HasDefaultValue, RES: Codable>(method: HTTPMethod = .GET, path: String, params: [String: String]? = nil, body: REQ? = nil) async -> Result<RES, EAPIError> {
        let item = MockEAPIItem(method: method, path: path)
        
        guard let mockDataURL = eapiURLMap[item] else {
            return .failure(.requestFailed)
        }
        
        do {
            let decoder = JSONDecoder()
            let item = try decoder.decode(RES.self, from: try Data(contentsOf: mockDataURL))
            return .success(item)
        } catch {
            return .failure(.invalidURL)
        }
    }
    
    
    func fetchStream<Query>(query: Query, cachePolicy: Apollo.CachePolicy?, context: (any Apollo.RequestContext)?, queue: DispatchQueue?) -> AsyncThrowingStream<Apollo.GraphQLResult<Query.Data>, Error> where Query : ApolloAPI.GraphQLQuery {
        AsyncThrowingStream { continuation in
            let queryTypeName = String(describing: type(of: query))
            
            guard let mockDataURL = queryURLMap[queryTypeName] else {
                continuation.finish(throwing: MockApolloFetcherError.missingMockDataURL(queryTypeName))

                return
            }
            
            do {
                let sendableQuery = SendableQuery(query: query)
                let graphQLResult = try GraphQLResult.mockedJSONResponse(for: sendableQuery.query, jsonURL: mockDataURL)
                
                continuation.yield(graphQLResult)
                continuation.finish()
            } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
                continuation.finish(throwing: MockApolloFetcherError.badJSON)
            } catch {
                continuation.finish(throwing: MockApolloFetcherError.notImplemented)
            }
        }
    }
    
    func fetchStream<Query>(query: Query, cachePolicy: Apollo.CachePolicy?, contextIdentifier: UUID?, context: (any Apollo.RequestContext)?, queue: DispatchQueue?) -> AsyncThrowingStream<Apollo.GraphQLResult<Query.Data>, any Error> where Query : ApolloAPI.GraphQLQuery {
        AsyncThrowingStream { continuation in
            let queryTypeName = String(describing: type(of: query))
            
            guard let mockDataURL = queryURLMap[queryTypeName] else {
                continuation.finish(throwing: MockApolloFetcherError.missingMockDataURL(queryTypeName))
                return
            }
            
            do {
                let sendableQuery = SendableQuery(query: query)
                let graphQLResult = try GraphQLResult.mockedJSONResponse(for: sendableQuery.query, jsonURL: mockDataURL)
                
                continuation.yield(graphQLResult)
                continuation.finish()
            } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
                continuation.finish(throwing: MockApolloFetcherError.badJSON)
            } catch {
                continuation.finish(throwing: MockApolloFetcherError.notImplemented)
            }
        }
    }
    
    func fetch<Query>(query: Query, cachePolicy: Apollo.CachePolicy? = nil, context: (any Apollo.RequestContext)? = nil, queue: DispatchQueue? = nil) async throws -> Apollo.GraphQLResult<Query.Data> where Query : ApolloAPI.GraphQLQuery {
        let queryTypeName = String(describing: type(of: query))
       
        guard let mockDataURL = queryURLMap[queryTypeName] else {
            throw MockApolloFetcherError.missingMockDataURL(queryTypeName)
        }
        
        do {
            let graphQLResult = try GraphQLResult.mockedJSONResponse(for: query, jsonURL: mockDataURL)
            
            return graphQLResult
        } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
            print("Could not parse JSON: \(error)")
            throw error
        }
    }

    func fetch<Query: ApolloAPI.GraphQLQuery>(query: Query, cachePolicy: Apollo.CachePolicy? = nil, contextIdentifier: UUID?, context: (any Apollo.RequestContext)?, queue: DispatchQueue? = nil) async throws -> Apollo.GraphQLResult<Query.Data> where Query : ApolloAPI.GraphQLQuery {
        let queryTypeName = String(describing: type(of: query))
       
        guard let mockDataURL = queryURLMap[queryTypeName] else {
            throw MockApolloFetcherError.missingMockDataURL(queryTypeName)
        }
        do {
            let graphQLResult = try GraphQLResult.mockedJSONResponse(for: query, jsonURL: mockDataURL)
            return graphQLResult
        } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
            print("Could not parse JSON: \(error)")
            throw error
        }}

    func perform<Mutation>(mutation: Mutation, publishResultToStore: Bool, context: (any Apollo.RequestContext)?, queue: DispatchQueue? = nil) async throws -> UXL.SendableGraphQLResult<Mutation.Data>? where Mutation : ApolloAPI.GraphQLMutation {
        let queryTypeName = String(describing: type(of: mutation))
       
        guard let mockDataURL = queryURLMap[queryTypeName] else {
            throw MockApolloFetcherError.missingMockDataURL(queryTypeName)
        }
        
        do {
            let graphQLResult = try GraphQLResult.mockedJSONResponse(for: mutation, jsonURL: mockDataURL)
            
            let data = try #require(graphQLResult.data)
            
            return SendableGraphQLResult(data: data, errors: nil, extensions: nil)
        } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
            print("Could not parse JSON: \(error)")
            throw error
        }
    }

    func perform<Mutation>(mutation: Mutation, publishResultToStore: Bool, contextIdentifier: UUID?, context: (any Apollo.RequestContext)?, queue: DispatchQueue?) async throws -> UXL.SendableGraphQLResult<Mutation.Data>? where Mutation : ApolloAPI.GraphQLMutation {
        let queryTypeName = String(describing: type(of: mutation))
       
        guard let mockDataURL = queryURLMap[queryTypeName] else {
            throw MockApolloFetcherError.missingMockDataURL(queryTypeName)
        }
        
        do {
            let graphQLResult = try GraphQLResult.mockedJSONResponse(for: mutation, jsonURL: mockDataURL)
            
            let data = try #require(graphQLResult.data)
            
            return SendableGraphQLResult(data: data, errors: nil, extensions: nil)
        } catch let error as JSONResponseParsingInterceptor.JSONResponseParsingError {
            print("Could not parse JSON: \(error)")
            throw error
        }
    }
}

enum MockApolloFetcherError: Error {
    case notImplemented
    case badJSON
    case missingMockDataURL(String)
}


struct SendableQuery<T: GraphQLQuery>: @unchecked Sendable {
    let query: T
}

struct SendableMutation<T: GraphQLMutation>: @unchecked Sendable {
    let mutation: T
}

extension GraphQLResult {
    public static func mockedJSONResponse<Operation: GraphQLOperation>(
        for operation: Operation,
        jsonString string: String) throws -> GraphQLResult where Data == Operation.Data {
            let data = string.data(using: .utf8)!
            guard let body = try? JSONSerializationFormat.deserialize(data: data) as? JSONObject else {
                throw JSONResponseParsingInterceptor.JSONResponseParsingError.couldNotParseToJSON(data: data)
            }
            
            let response = GraphQLResponse(operation: operation, body: body)
            return try response.parseResultFast()
    }
}


