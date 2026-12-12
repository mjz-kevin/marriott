//
//  UXLUnauthorizedTests.swift
//  UXLTests
//

import Foundation
import Testing
@testable import UXL

struct UXLUnauthorizedTests {
    @Test func body401DetectionAcceptsSpacedAndUnspacedJSON() {
        let spaced = Data(#"{"status":[{"httpStatus": 401}]}"#.utf8)
        let compact = Data(#"{"status":[{"httpStatus":401}]}"#.utf8)
        let ok = Data(#"{"status":[{"httpStatus": 200}]}"#.utf8)
        
        #expect(UXLUnauthorized.containsHTTPStatus(in: spaced))
        #expect(UXLUnauthorized.containsHTTPStatus(in: compact))
        #expect(UXLUnauthorized.containsHTTPStatus(in: ok) == false)
    }
    
    @Test func body401DetectionAcceptsAuthenticationErrorTypename() {
        let tripBody = Data(#"""
        {"data":{"commerce":{"__typename":"CommerceQuery","order":{"__typename":"CommerceOrderQuery","orderByConfirmationNumber":{"__typename":"AuthenticationError"}}}}}
        """#.utf8)
        let compact = Data(#"{"__typename":"AuthenticationError"}"#.utf8)
        
        #expect(UXLUnauthorized.containsHTTPStatus(in: tripBody))
        #expect(UXLUnauthorized.containsHTTPStatus(in: compact))
    }
    
    @Test func body401DetectionIgnoresSOAPFaultWithoutHTTPStatus() {
        let cobrandFault = Data(#"{"faultcode":"Server","faultstring":"1012117 - Invalid token. The token has expired."}"#.utf8)
        #expect(UXLUnauthorized.containsHTTPStatus(in: cobrandFault) == false)
    }
    
    @Test func matchesHTTP401AndBody401() {
        let body401 = Data(#"{"status":[{"httpStatus": 401}]}"#.utf8)
        #expect(UXLUnauthorized.matches(statusCode: 401, data: Data()))
        #expect(UXLUnauthorized.matches(statusCode: 200, data: body401))
        #expect(UXLUnauthorized.matches(statusCode: 200, data: Data()) == false)
        #expect(UXLUnauthorized.matches(statusCode: 500, data: body401) == false)
    }
}
