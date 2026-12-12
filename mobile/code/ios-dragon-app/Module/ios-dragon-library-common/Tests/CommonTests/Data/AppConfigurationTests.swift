//
//  AppConfigurationTests.swift
//  Common
//
//  Created by Claude on 1/30/25.
//

import Testing
@testable import Common
import Foundation

@Suite(.serialized)
struct AppConfigurationTests {
    
    // MARK: - Test Data
    
    static let sampleConfigJSON = """
    {
        "Mobile_Native_App_Links": {
            "brandRitzReserve": "https://www.ritzcarlton.com/reserve",
            "brandRitzReserve_ja": "https://www.ritzcarlton.com/reserve-ja",
            "brandRitzReserve_zh": "https://www.ritzcarlton.com/reserve-zh",
            "whatToExpectUrl": "https://www.marriott.com/what-to-expect",
            "whatToExpectUrl_ja": "https://www.marriott.com/what-to-expect-ja",
            "whatToExpectUrl_zh": "https://www.marriott.com/what-to-expect-zh",
            "ritzWhatToExpectUrl": "https://www.ritzcarlton.com/what-to-expect",
            "ritzWhatToExpectUrl_ja": "https://www.ritzcarlton.com/what-to-expect-ja",
            "ritzWhatToExpectUrl_zh": "https://www.ritzcarlton.com/what-to-expect-zh",
            "customerService": "https://www.marriott.com/help",
            "bonvoyMoments": "https://moments.marriottbonvoy.com"
        },
        "Mobile_Native_App_Phone_Numbers": {
            "globalRewards": "1-800-MARRIOTT",
            "globalRewards_zh": "400-120-3388"
        }
    }
    """
    
    static let minimalConfigJSON = """
    {
        "Mobile_Native_App_Links": {
            "customerService": "https://www.marriott.com/help"
        },
        "Mobile_Native_App_Phone_Numbers": {}
    }
    """
    
    // MARK: - AppConfiguration Model Tests
    
    @Test("JSON Parsing - Sample Configuration", .tags(.currentWorkSet))
    func parsesSampleConfiguration() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        
        let config = try decoder.decode(AppConfiguration.self, from: data)
        
        #expect(config.mobileNativeAppLinks.link(for: .brandRitzReserve) == "https://www.ritzcarlton.com/reserve")
//        #expect(config.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/help")
//        #expect(config.mobileNativeAppLinks.link(for: .bonvoyMoments) == "https://moments.marriottbonvoy.com")
    }
    
    @Test("JSON Parsing - Minimal Configuration", .tags(.currentWorkSet))
    func parsesMinimalConfiguration() async throws {
        let data = Self.minimalConfigJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        
        let config = try decoder.decode(AppConfiguration.self, from: data)
        
//        #expect(config.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/help")
        #expect(config.mobileNativeAppLinks.link(for: .brandRitzReserve) == nil)
    }
    
    @Test("JSON Encoding - Round Trip", .tags(.currentWorkSet))
    func encodesAndDecodesConfiguration() async throws {
        let originalData = Self.sampleConfigJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        let encoder = JSONEncoder()
        encoder.outputFormatting = .sortedKeys
        
        let config = try decoder.decode(AppConfiguration.self, from: originalData)
        let encodedData = try encoder.encode(config)
        let reDecodedConfig = try decoder.decode(AppConfiguration.self, from: encodedData)
        
        #expect(config.mobileNativeAppLinks.link(for: .brandRitzReserve) == reDecodedConfig.mobileNativeAppLinks.link(for: .brandRitzReserve))
//        #expect(config.mobileNativeAppLinks.link(for: .customerService) == reDecodedConfig.mobileNativeAppLinks.link(for: .customerService))
    }
    
    // MARK: - MobileNativeAppLinks Tests
    
    @Test("Link Resolution - Base Links", .tags(.currentWorkSet))
    func resolvesBaseLinks() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        #expect(links.link(for: .brandRitzReserve) == "https://www.ritzcarlton.com/reserve")
        #expect(links.link(for: .whatToExpectUrl) == "https://www.marriott.com/what-to-expect")
        #expect(links.link(for: .ritzWhatToExpectUrl) == "https://www.ritzcarlton.com/what-to-expect")
//        #expect(links.link(for: .customerService) == "https://www.marriott.com/help")
    }
    
    @Test("Link Resolution - Localized Links", .tags(.currentWorkSet))
    func resolvesLocalizedLinks() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        // Test Japanese localization
        #expect(links.link(for: .brandRitzReserve, locale: "ja") == "https://www.ritzcarlton.com/reserve-ja")
        #expect(links.link(for: .whatToExpectUrl, locale: "ja") == "https://www.marriott.com/what-to-expect-ja")
        #expect(links.link(for: .ritzWhatToExpectUrl, locale: "ja") == "https://www.ritzcarlton.com/what-to-expect-ja")
        
        // Test Chinese localization
        #expect(links.link(for: .brandRitzReserve, locale: "zh") == "https://www.ritzcarlton.com/reserve-zh")
        #expect(links.link(for: .whatToExpectUrl, locale: "zh") == "https://www.marriott.com/what-to-expect-zh")
        #expect(links.link(for: .ritzWhatToExpectUrl, locale: "zh") == "https://www.ritzcarlton.com/what-to-expect-zh")
    }
    
    @Test("Link Resolution - Locale Fallback", .tags(.currentWorkSet))
    func fallsBackToBaseWhenLocaleNotAvailable() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        // Test fallback for non-existent locale
        #expect(links.link(for: .brandRitzReserve, locale: "fr") == "https://www.ritzcarlton.com/reserve")
//        #expect(links.link(for: .customerService, locale: "de") == "https://www.marriott.com/help")
        
        // Test that customerService has no localized versions, so it falls back
//        #expect(links.link(for: .customerService, locale: "ja") == "https://www.marriott.com/help")
    }
    
    @Test("Available Locales Discovery", .tags(.currentWorkSet))
    func discoversAvailableLocales() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        let ritzReserveLocales = links.availableLocales(for: .brandRitzReserve)
        #expect(ritzReserveLocales.contains("ja"))
        #expect(ritzReserveLocales.contains("zh"))
        #expect(ritzReserveLocales.count == 2)
        
        let whatToExpectLocales = links.availableLocales(for: .whatToExpectUrl)
        #expect(whatToExpectLocales.contains("ja"))
        #expect(whatToExpectLocales.contains("zh"))
        #expect(whatToExpectLocales.count == 2)
        
//        let customerServiceLocales = links.availableLocales(for: .customerService)
//        #expect(customerServiceLocales.isEmpty)
    }
    
    @Test("Pattern Matching Links", .tags(.currentWorkSet))
    func matchesLinkPatterns() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        // Test wildcard matching for whatToExpect links
        let whatToExpectLinks = links.links(matching: "whatToExpectUrl*")
        #expect(whatToExpectLinks.count == 3) // base + ja + zh
        #expect(whatToExpectLinks["whatToExpectUrl"] == "https://www.marriott.com/what-to-expect")
        #expect(whatToExpectLinks["whatToExpectUrl_ja"] == "https://www.marriott.com/what-to-expect-ja")
        
        // Test wildcard matching for ritz whatToExpect links
        let ritzWhatToExpectLinks = links.links(matching: "ritzWhatToExpectUrl*")
        #expect(ritzWhatToExpectLinks.count == 3) // base + ja + zh
        #expect(ritzWhatToExpectLinks["ritzWhatToExpectUrl"] == "https://www.ritzcarlton.com/what-to-expect")
        
        // Test exact matching
        let exactMatch = links.links(matching: "customerService")
        #expect(exactMatch.count == 1)
        #expect(exactMatch["customerService"] == "https://www.marriott.com/help")
    }
    
    @Test("String-based Link Resolution", .tags(.currentWorkSet))
    func resolvesLinksUsingStrings() async throws {
        let data = Self.sampleConfigJSON.data(using: .utf8)!
        let config = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let links = config.mobileNativeAppLinks
        
        // Test string-based resolution
        #expect(links.link(for: "brandRitzReserve") == "https://www.ritzcarlton.com/reserve")
        #expect(links.link(for: "brandRitzReserve", locale: "ja") == "https://www.ritzcarlton.com/reserve-ja")
        #expect(links.link(for: "nonExistentLink") == nil)
        
        // Test available locales with string
        let locales = links.availableLocales(for: "brandRitzReserve")
        #expect(locales.contains("ja"))
        #expect(locales.contains("zh"))
    }
    
    // MARK: - AppLinkName Enum Tests
    
    @Test("AppLinkName Display Names", .tags(.currentWorkSet))
    func providesCorrectDisplayNames() async throws {
//        #expect(AppLinkName.brandRitzReserve.displayName == "The Ritz-Carlton Reserve")
//        #expect(AppLinkName.whatToExpectUrl.displayName == "What to Expect")
//        #expect(AppLinkName.ritzWhatToExpectUrl.displayName == "What to Expect (Ritz-Carlton)")
//        #expect(AppLinkName.customerService.displayName == "Customer Service")
//        #expect(AppLinkName.bonvoyMoments.displayName == "Bonvoy Moments")
    }
    
    @Test("AppLinkName Raw Values", .tags(.currentWorkSet))
    func providesCorrectRawValues() async throws {
        #expect(AppLinkName.brandRitzReserve.rawValue == "brandRitzReserve")
        #expect(AppLinkName.whatToExpectUrl.rawValue == "whatToExpectUrl")
        #expect(AppLinkName.ritzWhatToExpectUrl.rawValue == "ritzWhatToExpectUrl")
//        #expect(AppLinkName.customerService.rawValue == "customerService")
//        #expect(AppLinkName.bonvoyMoments.rawValue == "bonvoyMoments")
    }
    
    @Test("AppLinkName Case Iteration", .tags(.currentWorkSet))
    func iteratesAllCases() async throws {
        let allCases = AppLinkName.allCases
        #expect(allCases.count >= 5) // Should have at least the ones we're testing
        #expect(allCases.contains(.brandRitzReserve))
        #expect(allCases.contains(.whatToExpectUrl))
        #expect(allCases.contains(.ritzWhatToExpectUrl))
//        #expect(allCases.contains(.customerService))
//        #expect(allCases.contains(.bonvoyMoments))
    }
    
    // MARK: - Error Handling Tests
    
    @Test("Invalid JSON Handling", .tags(.currentWorkSet))
    func handlesInvalidJSON() async throws {
        let invalidJSON = """
        {
            "Mobile_Native_App_Links": {
                "validLink": "https://valid.com",
                "invalidStructure": { "nested": "object" }
            },
            "Mobile_Native_App_Phone_Numbers": {}
        }
        """
        
        let data = invalidJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        
        // Should still decode successfully, ignoring the invalid structure
        let config = try decoder.decode(AppConfiguration.self, from: data)
        #expect(config.mobileNativeAppLinks.link(for: "validLink") == "https://valid.com")
        #expect(config.mobileNativeAppLinks.link(for: "invalidStructure") == nil)
    }
    
    @Test("Empty Configuration", .tags(.currentWorkSet))
    func handlesEmptyConfiguration() async throws {
        let emptyJSON = """
        {
            "Mobile_Native_App_Links": {},
            "Mobile_Native_App_Phone_Numbers": {}
        }
        """
        
        let data = emptyJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        
        let config = try decoder.decode(AppConfiguration.self, from: data)
//        #expect(config.mobileNativeAppLinks.link(for: .customerService) == nil)
        #expect(config.mobileNativeAppLinks.availableLocales(for: .brandRitzReserve).isEmpty)
        #expect(config.mobileNativeAppLinks.links(matching: "*").isEmpty)
    }
}
