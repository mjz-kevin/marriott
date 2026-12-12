//
//  EdgeOneInterceptor.swift
//  DragonApp
//
//  Created by Tao on 2026/5/26.
//

import Foundation
import UXL
import Apollo
import Common

final class CBDTInterceptor: UXLHTTPInterceptor, EAPIInterceptor, Sendable {
    
    init() { }
    
    func intercept(request: URLRequest, next: @Sendable (URLRequest) async throws -> Apollo.HTTPResponse) async throws -> Apollo.HTTPResponse {
        var newRequest = request
        addPrivacyIgnoreHeader(&newRequest)
        return try await next(newRequest)
    }
    
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        var newRequest = request
        addPrivacyIgnoreHeader(&newRequest)
        return newRequest
    }
    
    func addPrivacyIgnoreHeader(_ request: inout URLRequest) {
        request.addValue(
            CodeGuards.cbdtPrivacy.isEnabled ? "false" : "true",
            forHTTPHeaderField: "x-privacy-ignore"
        )
    }
}
