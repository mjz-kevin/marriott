//
//  EAPIPropertyCodeInterceptor.swift
//  UXL
//
//  Created by Money.Ai on 2026/4/22.
//

import Foundation

public struct EAPIPropertyCodeInterceptor: EAPIInterceptor {
    private static let propertyCodeHeader = "x-property-code"
    private static let paymentMethodsPath = "/v3/payment-methods"

    public init() {}

    public func interceptRequest(_ request: URLRequest) -> URLRequest {
        guard let path = request.url?.path,
              isPaymentMethodsPath(path) else {
            return request
        }

        guard let propertyCode = TaskLocal.propertyCode,
              !propertyCode.isEmpty else {
            return request
        }

        var newRequest = request
        var headers = newRequest.allHTTPHeaderFields ?? [:]

        if headers[Self.propertyCodeHeader] == nil {
            headers[Self.propertyCodeHeader] = propertyCode
            newRequest.allHTTPHeaderFields = headers
        }

        return newRequest
    }

    private func isPaymentMethodsPath(_ path: String) -> Bool {
        path == Self.paymentMethodsPath || path.hasPrefix("\(Self.paymentMethodsPath)/")
    }
}
