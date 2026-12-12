//
//  UXLUnauthorizedBodyInterceptor.swift
//  UXL
//

import Foundation
import Apollo

struct UXLUnauthorizedBodyError: Error {
    let response: HTTPURLResponse
    let chunk: Data
}

/// HTTP adapter only: UXL often returns HTTP 200 with 401 / `AuthenticationError` in the body.
/// Turns that into `UXLUnauthorizedBodyError` so `GraphQLRefreshTokenInterceptor` can refresh.
/// Does not refresh or retry.
struct UXLUnauthorizedBodyInterceptor: HTTPInterceptor {
    func intercept(request: URLRequest, next: NextHTTPInterceptorFunction) async throws -> HTTPResponse {
        let hasBearer = request.value(forHTTPHeaderField: URLRequest.HeaderKey.Authorization)?.contains("Bearer") == true
        return try await next(request).mapChunks { (response, chunk) in
            guard hasBearer,
                  response.statusCode != 401,
                  UXLUnauthorized.containsHTTPStatus(in: chunk) else {
                return chunk
            }
            throw UXLUnauthorizedBodyError(response: response, chunk: chunk)
        }
    }
}
