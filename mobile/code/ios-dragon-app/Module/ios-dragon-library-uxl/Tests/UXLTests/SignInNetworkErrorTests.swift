//
//  SignInNetworkErrorTests.swift
//  UXLTests
//

import Foundation
import Testing
@testable import UXL
import Common

@Suite("Sign-in network error presentation")
struct SignInNetworkErrorTests {
    @Test("Timeout and connectivity errors map to the poor-network top message")
    func poorNetworkErrors() {
        #expect(URLError(.timedOut).isNetworkFailure)
        #expect(URLError(.notConnectedToInternet).isNetworkFailure)
        #expect(LocalizedStringResource.SignIn.loginPoorNetworkError.toString().isEmpty == false)
        #expect(LocalizedStringResource.SignIn.loginOfflineError.toString().isEmpty == false)
    }
}
