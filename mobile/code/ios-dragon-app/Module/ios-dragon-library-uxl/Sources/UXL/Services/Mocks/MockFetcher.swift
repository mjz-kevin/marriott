//
//  MockFetcher.swift
//  UXL
//
//  Created by Bain Kennedy on 10/17/25.
//

import Foundation
import Apollo

public struct MockEAPIItem: Sendable, Hashable {
    var method: HTTPMethod = .GET
    var path: String
    
}



public struct MockFetcher {
    let mockRegistry: UXLMockRegistry
    private var eapiURLMap: [MockEAPIItem: String] = [:]
    
    public init(mockRegistry: UXLMockRegistry, eapiURLMap: [MockEAPIItem: String] = [:]) {
        self.mockRegistry = mockRegistry
        self.eapiURLMap = eapiURLMap
    }
    
    public func request<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String : String]? = nil, cachePolicy: NSURLRequest.CachePolicy) async -> Result<RES, EAPIError> {
        let emptyBody: EmptyBody? = nil
        return await request(method: method, path: path, headers: headers,  params: params, body: emptyBody)
    }
    
    public func request<REQ: Codable, RES: Codable>(method: HTTPMethod = .GET, path: String, headers: [String: String]?, params: [String: String]? = nil, body: REQ? = nil) async -> Result<RES, EAPIError> {
        
        print("Requesting \(method) \(path)")
        
        let item = MockEAPIItem(method: method, path: path)
        
        guard let mockDataString = eapiURLMap[item] else {
            return .failure(.requestFailed)
        }
        
        do {
            let decoder = JSONDecoder()
            let item = try decoder.decode(RES.self, from: mockDataString.data(using: .utf8)!)
            return .success(item)
        } catch {
            return .failure(.invalidURL)
        }
    }
    
    public func requestSecurity<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String : String]? = nil) async -> Result<RES, EAPIError> {
        let emptyBody: EmptyBody? = nil
        return await request(method: method, path: path,  params: params, body: emptyBody)
    }
    
    public func requestSecurity<REQ: Codable, RES: Codable>(method: HTTPMethod = .GET, path: String, headers: [String: String]?, params: [String: String]? = nil, body: REQ? = nil) async -> Result<RES, EAPIError> {
        await request(method: method, path: path, headers: headers, params: params, body: body)
    }
}

extension MockFetcher: FetcherAsync {
    public func fetch<Query: GraphQLQuery>(query: Query, cachePolicy: CachePolicy.Query.SingleResponse?, requestConfiguration: RequestConfiguration?) async throws -> GraphQLResponse<Query> where Query.ResponseFormat == SingleResponseFormat {
        let graphQLResponse = mockRegistry.mockResult(for: query)
        return graphQLResponse
    }
    
    // Stream fetch for incremental responses (@defer, cacheAndNetwork, etc.)
    public func fetchStream<Query: GraphQLQuery>(query: Query) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error> {
        AsyncThrowingStream { continuation in
            let graphQLResponse = mockRegistry.mockResult(for: query)
            
            continuation.yield(graphQLResponse)
            continuation.finish()
        }
    }
    
    // Stream fetch with explicit fetch behavior for TTL-aware caching
    public func fetchStream<Query: GraphQLQuery>(query: Query, fetchBehavior: FetchBehavior) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error> {
        AsyncThrowingStream { continuation in
            let graphQLResponse = mockRegistry.mockResult(for: query)

            continuation.yield(graphQLResponse)
            continuation.finish()
        }
    }

    // Mutation perform
    public func perform<Mutation: GraphQLMutation>( mutation: Mutation, requestConfiguration: RequestConfiguration? ) async throws -> GraphQLResponse<Mutation> where Mutation.ResponseFormat == SingleResponseFormat {
        let graphQLResponse = mockRegistry.mockResult(for: mutation)
        return graphQLResponse
    }
}


public enum MockApolloFetcherError: Error {
    case notImplemented
    case badJSON
    case missingMockDataURL(String)
}


public extension JSONResponseParsingInterceptor {
    enum JSONResponseParsingError: Error {
        case noResponseToParse
        case couldNotParseToJSON(data: Data)
    }
}

extension GraphQLResponse {
    public static func mockedJSONResponse(
        for operation: any GraphQLOperation,
        jsonString string: String) async throws -> GraphQLResponse<Operation> {
            guard let data = string.data(using: .utf8) else {
                print("No String data found")
                fatalError("Could not convert to data")
            }
            
            do {
                if let body = try JSONSerialization.jsonObject(with: data, options: [.allowFragments, .mutableLeaves]) as? JSONObject {
                    let bodyData = try await Operation.Data(data: body)
                    
                    let response = GraphQLResponse(data: bodyData, extensions: nil, errors: nil, source: .server, dependentKeys: nil)
                    return response
                }
                
                throw JSONResponseParsingInterceptor.JSONResponseParsingError.couldNotParseToJSON(data: data)
            } catch {
                print("Error parsing JSON: \(error)")
                throw JSONResponseParsingInterceptor.JSONResponseParsingError.couldNotParseToJSON(data: data)
            }
            
        }
}




