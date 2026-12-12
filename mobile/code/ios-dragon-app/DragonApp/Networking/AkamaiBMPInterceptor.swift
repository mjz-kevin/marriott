//
//  AkamaiBMPInterceptor.swift
//  DragonApp
//
//  Created by Bain Kennedy on 11/3/25.
//

import Foundation
import AkamaiBMP
import Apollo
import UXL

enum AkamaiChallengeResult {
    case success
    case failure(String)
    case cancel
}

// MARK: - GraphQL Interceptor
final class AkamaiBMPGraphQLInterceptor: UXLHTTPInterceptor, GraphQLInterceptor, @unchecked Sendable {
    init() {}
    
    func intercept<Request>(request: Request, next: @Sendable (Request) async -> Apollo.InterceptorResultStream<Request>) async throws -> Apollo.InterceptorResultStream<Request> where Request : Apollo.GraphQLRequest {
        var modifiedRequest = request
        if let sensorData = AkamaiBMPRuntimeState.sensorDataIfReady() {
            modifiedRequest.addHeader(name: "X-acf-sensor-data", value: sensorData)
        }

        return await next(modifiedRequest).map { response in
            /// Akamai challenge
            return response
        }
    }
    
    
    func intercept(request: URLRequest, next: @Sendable (URLRequest) async throws -> Apollo.HTTPResponse) async throws -> Apollo.HTTPResponse {
        var modifiedRequest = request
        if let sensorData = AkamaiBMPRuntimeState.sensorDataIfReady() {
            modifiedRequest.addValue(sensorData, forHTTPHeaderField: "X-acf-sensor-data")
        }
        return try await next(modifiedRequest).mapChunks { response, data in
            /// Akamai challenge
            return data
        }
    }
}

// MARK: - EAPI Interceptor
final class AkamaiBMPEAPIInterceptor: EAPIInterceptor, @unchecked Sendable {
    init() {}


    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        var modifiedRequest = request
        if let sensorData = AkamaiBMPRuntimeState.sensorDataIfReady() {
            modifiedRequest.addValue(sensorData, forHTTPHeaderField: "X-acf-sensor-data")
        }
        return modifiedRequest
    }
}
