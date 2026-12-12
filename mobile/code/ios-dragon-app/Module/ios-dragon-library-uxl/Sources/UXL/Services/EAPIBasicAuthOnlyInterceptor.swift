//
//  File.swift
//  UXL
//
//  Created by Tao on 2026/1/9.
//  

import Foundation

public struct EAPIBasicAuthOnlyInterceptor: EAPIInterceptor {
    static let Authorization = URLRequest.HeaderKey.Authorization
    static let Basic = "Basic "
    
    private let basicCredential: BasicCredential
    let pathPrefixes: [String] = [
        "/v2/rate-collections",
        "/v3/auth/token-auth"
    ]
    
    public init(basicCredential: BasicCredential) {
        self.basicCredential = basicCredential
    }
    
    public func interceptRequest(_ request: URLRequest) -> URLRequest {
        let isTargetRequest = pathPrefixes.contains { pathPrefix in
            request.url?.path().hasPrefix(pathPrefix) == true
        }
        
        guard isTargetRequest, (request.allHTTPHeaderFields?[Self.Authorization] ?? "").hasPrefix(Self.Basic) == false else {
            return request
        }
        
        var newRequest = request
        var headers = newRequest.allHTTPHeaderFields ?? [:]
        headers[Self.Authorization] = basicCredential.basicAuthHeader
        newRequest.allHTTPHeaderFields = headers
        return newRequest
    }
}

