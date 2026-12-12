//
//  RefreshHTTPStatusTests.swift
//  UXLTests
//

import Foundation
import Testing
@testable import UXL

struct RefreshHTTPStatusTests {
    @Test func parsesGraphQLExtensionsHttpStatus() {
        #expect(
            httpStatus(
                fromGraphQLExtensions: ["code": "UNAUTHORIZED", "httpStatus": 401]
            ) == 401
        )
        #expect(
            httpStatus(
                fromGraphQLExtensions: ["httpStatus": NSNumber(value: 401)]
            ) == 401
        )
        #expect(
            httpStatus(
                fromGraphQLExtensions: ["code": "UNAUTHORIZED"]
            ) == nil
        )
        #expect(httpStatus(fromGraphQLExtensions: nil) == nil)
    }
}
