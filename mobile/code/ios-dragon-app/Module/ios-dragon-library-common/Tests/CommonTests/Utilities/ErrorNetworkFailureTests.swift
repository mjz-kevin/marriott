//
//  ErrorNetworkFailureTests.swift
//  CommonTests
//

import Foundation
import Testing
@testable import Common

@Suite("Error network failure tests")
struct ErrorNetworkFailureTests {
    @Test("Timeout and connectivity URLErrors are network failures")
    func urlErrorConnectivity() {
        #expect(URLError(.timedOut).isNetworkFailure)
        #expect(URLError(.notConnectedToInternet).isNetworkFailure)
        #expect(URLError(.networkConnectionLost).isNetworkFailure)
        #expect(URLError(.cannotConnectToHost).isNetworkFailure)
        #expect(URLError(.cannotFindHost).isNetworkFailure)
        #expect(URLError(.dnsLookupFailed).isNetworkFailure)
    }

    @Test("Unrelated URLErrors are not network failures")
    func urlErrorNonConnectivity() {
        #expect(!URLError(.badURL).isNetworkFailure)
        #expect(!URLError(.cancelled).isNetworkFailure)
    }

    @Test("NSURLErrorDomain connectivity codes are network failures")
    func nsurlErrorDomain() {
        let error = NSError(domain: NSURLErrorDomain, code: URLError.cannotFindHost.rawValue)
        #expect(error.isNetworkFailure)
    }

    @Test("POSIX timeout is a network failure")
    func posixTimeout() {
        let error = NSError(domain: NSPOSIXErrorDomain, code: Int(ETIMEDOUT))
        #expect(error.isNetworkFailure)
    }

    @Test("Nested underlying URLError is unwrapped")
    func nestedUnderlyingURLError() {
        let inner = NSError(
            domain: "Apollo",
            code: 1,
            userInfo: [NSUnderlyingErrorKey: URLError(.dnsLookupFailed)]
        )
        let wrapped = NSError(
            domain: "Transport",
            code: 2,
            userInfo: [NSUnderlyingErrorKey: inner]
        )
        #expect(wrapped.isNetworkFailure)
    }
}
