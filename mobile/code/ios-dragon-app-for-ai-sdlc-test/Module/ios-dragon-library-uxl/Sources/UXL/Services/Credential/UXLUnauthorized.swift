//
//  UXLUnauthorized.swift
//  UXL
//

import Foundation

/// Detects unauthorized HTTP/GraphQL payloads. Does not refresh or decide forced sign-in.
enum UXLUnauthorized {
    /// HTTP 200 bodies that still mean an expired/invalid access token:
    /// Android `DSAPNetworkInterceptor` (`"httpStatus": 401`), plus China UXL
    /// `AuthenticationError` unions that omit `httpStatus` from the GraphQL selection.
    static func containsHTTPStatus(in data: Data) -> Bool {
        guard let body = String(data: data, encoding: .utf8) else { return false }
        let markers = [
            "\"httpStatus\": 401",
            "\"httpStatus\":401",
            "\"__typename\":\"AuthenticationError\"",
            "\"__typename\": \"AuthenticationError\"",
        ]
        return markers.contains { body.contains($0) }
    }
    
    /// HTTP 401, or HTTP 2xx whose body still means unauthorized (see `containsHTTPStatus`).
    static func matches(statusCode: Int, data: Data) -> Bool {
        if statusCode == 401 { return true }
        return (200...299).contains(statusCode) && containsHTTPStatus(in: data)
    }
}
