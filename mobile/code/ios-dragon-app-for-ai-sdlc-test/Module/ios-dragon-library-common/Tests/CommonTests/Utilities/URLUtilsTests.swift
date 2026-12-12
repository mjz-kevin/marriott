//
//  URLUtilsTests.swift
//  CommonTests
//
//  Created by mhou516 on 2026/3/3.
//

import Testing
import Foundation
@testable import Common

@Suite("URL+Utils Tests")
struct URLUtilsTests {

    // MARK: - isWebURL

    @Test("https URL is a web URL")
    func httpsIsWebURL() {
        let url = URL(string: "https://www.marriott.com")!
        #expect(url.isWebURL == true)
    }

    @Test("http URL is a web URL")
    func httpIsWebURL() {
        let url = URL(string: "http://www.marriott.com")!
        #expect(url.isWebURL == true)
    }

    @Test("Deep link scheme is not a web URL")
    func deepLinkIsNotWebURL() {
        let url = URL(string: "marriottcn://mobile?fid=SR")!
        #expect(url.isWebURL == false)
    }

    @Test("tel scheme is not a web URL")
    func telIsNotWebURL() {
        let url = URL(string: "tel:+1234567890")!
        #expect(url.isWebURL == false)
    }

    @Test("mailto scheme is not a web URL")
    func mailtoIsNotWebURL() {
        let url = URL(string: "mailto:test@example.com")!
        #expect(url.isWebURL == false)
    }

    @Test("ftp scheme is not a web URL")
    func ftpIsNotWebURL() {
        let url = URL(string: "ftp://files.example.com")!
        #expect(url.isWebURL == false)
    }
}
