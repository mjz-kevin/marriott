//
//  RequestLogginInterceptor.swift
//  UXL
//
//  Created by Bain Kennedy on 10/14/25.
//

import Foundation
import Apollo
import os



struct GraphQLLoggingInterceptor: GraphQLInterceptor {
    func intercept<Request: GraphQLRequest>( request: Request, next: NextInterceptorFunction<Request> ) async throws -> InterceptorResultStream<Request> {
        let operationName = type(of: request.operation).operationName
        UXLUtility.log("🚀 GraphQL Query: \(operationName)" )
        
        return await next(request)
            .map { result in
                UXLUtility.log("✅ Response received for: \(operationName)")
                return result
            }
            .mapErrors { error in
                UXLUtility.log("Error Logging Interceptor: \(error)", .error)
                throw error
            }
    }
}


struct AuthErrorInterceptor: HTTPInterceptor {
    func intercept(request: URLRequest, next: @Sendable (URLRequest) async throws -> Apollo.HTTPResponse) async throws -> Apollo.HTTPResponse {
        return try await next(request)
    }
}
