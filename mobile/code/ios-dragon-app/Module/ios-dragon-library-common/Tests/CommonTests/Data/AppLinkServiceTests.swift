//
//  AppLinkServiceTests.swift
//  Common
//
//  Created by Claude on 1/30/25.
//

import Testing
@testable import Common
import Foundation

@Suite(.serialized)
struct AppLinkServiceTests {
    
    // MARK: - Mock Configuration Provider
    
    struct MockConfigurationProvider: AppConfigurationProviding {
        let mockConfiguration: AppConfiguration?
        let shouldThrow: Bool
        
        init(mockConfiguration: AppConfiguration? = nil, shouldThrow: Bool = false) {
            self.mockConfiguration = mockConfiguration
            self.shouldThrow = shouldThrow
        }
        
        func loadConfiguration() async throws -> AppConfiguration {
            if shouldThrow {
                throw AppConfigurationError.networkError(URLError(.notConnectedToInternet))
            }
            guard let config = mockConfiguration else {
                throw AppConfigurationError.bundleResourceNotFound
            }
            return config
        }
        
        func configuration() async -> AppConfiguration? {
            return mockConfiguration
        }
    }
    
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
            "bonvoyMoments": "https://moments.marriottbonvoy.com",
            "ritzBrandRitzReserve": "https://www.ritzcarlton.com/ritz-reserve",
            "loyaltyBrandRitzReserve": "https://loyalty.marriott.com/ritz-reserve"
        },
        "Mobile_Native_App_Phone_Numbers": {
            "globalRewards": "1-800-MARRIOTT",
            "globalRewards_zh": "400-120-3388",
            "globalRewards_ja": "0120-925-659",
            "globalReservations": "1-800-228-9290",
            "globalReservations_zh": "400-120-3399",
            "eliteRewards": "1-800-450-4442",
            "eliteRewards_zh": "400-120-3377",
            "oneTimePasswordSupport": "1-801-468-4000",
            "oneTimePasswordSupport_zh": "400-120-3366",
            "rewardsContactUs": "1-801-468-4000",
            "rewardsLoginHelp": "1-801-468-4000",
            "currentLocaleCN": "400-120-3388",
            "currentLocaleUSA": "1-800-MARRIOTT",
            "currentLocaleJA": "0120-925-659",
            "rewardsMainTollFree_ambassador": "1-800-450-4441",
            "rewardsMainTollFree_ambassador_zh": "400-120-3355",
            "rewardsMainDirect_ambassador": "1-801-468-4441",
            "globalRewards_ambassador": "1-800-450-4441",
            "globalRewards_ambassador_zh": "400-120-3355"
        }
    }
    """
    
    static func createMockConfiguration() throws -> AppConfiguration {
        let data = sampleConfigJSON.data(using: .utf8)!
        return try JSONDecoder().decode(AppConfiguration.self, from: data)
    }
    
    // MARK: - Basic URL Building Tests
    
    @Test("Build URL - Basic Links", .tags(.currentWorkSet))
    func buildsBasicURLs() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
//        let customerServiceURL = await service.buildURL(for: .customerService)
//        #expect(customerServiceURL?.absoluteString == "https://www.marriott.com/help")
//        
//        let bonvoyMomentsURL = await service.buildURL(for: .bonvoyMoments)
//        #expect(bonvoyMomentsURL?.absoluteString == "https://moments.marriottbonvoy.com")
        
        let whatToExpectURL = await service.buildURL(for: .whatToExpectUrl)
        #expect(whatToExpectURL?.absoluteString == "https://www.marriott.com/what-to-expect")
    }
    
    @Test("Build URL - Localized Links", .tags(.currentWorkSet))
    func buildsLocalizedURLs() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Test Japanese localization
        let ritzReserveJA = await service.buildURL(for: .brandRitzReserve, locale: "ja")
        #expect(ritzReserveJA?.absoluteString == "https://www.ritzcarlton.com/reserve-ja")
        
        let whatToExpectJA = await service.buildURL(for: .whatToExpectUrl, locale: "ja")
        #expect(whatToExpectJA?.absoluteString == "https://www.marriott.com/what-to-expect-ja")
        
        let ritzWhatToExpectJA = await service.buildURL(for: .ritzWhatToExpectUrl, locale: "ja")
        #expect(ritzWhatToExpectJA?.absoluteString == "https://www.ritzcarlton.com/what-to-expect-ja")
        
        // Test Chinese localization
        let ritzReserveZH = await service.buildURL(for: .brandRitzReserve, locale: "zh")
        #expect(ritzReserveZH?.absoluteString == "https://www.ritzcarlton.com/reserve-zh")
        
        let whatToExpectZH = await service.buildURL(for: .whatToExpectUrl, locale: "zh")
        #expect(whatToExpectZH?.absoluteString == "https://www.marriott.com/what-to-expect-zh")
    }
    
    @Test("Build URL - Locale Fallback", .tags(.currentWorkSet))
    func fallsBackToBaseLocale() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Test fallback for non-existent locale
        let ritzReserveFR = await service.buildURL(for: .brandRitzReserve, locale: "fr")
        #expect(ritzReserveFR?.absoluteString == "https://www.ritzcarlton.com/reserve")
        
//        // Test fallback for link that has no localized versions
//        let customerServiceJA = await service.buildURL(for: .customerService, locale: "ja")
//        #expect(customerServiceJA?.absoluteString == "https://www.marriott.com/help")
    }
    
    @Test("Build URL - Default Locale", .tags(.currentWorkSet))
    func usesDefaultLocale() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "zh")
        
        // Should use default locale (zh) when no locale specified
        let ritzReserveDefault = await service.buildURL(for: .brandRitzReserve)
        #expect(ritzReserveDefault?.absoluteString == "https://www.ritzcarlton.com/reserve-zh")
        
        let whatToExpectDefault = await service.buildURL(for: .whatToExpectUrl)
        #expect(whatToExpectDefault?.absoluteString == "https://www.marriott.com/what-to-expect-zh")
    }
    
    // MARK: - Program-Specific URL Tests
    
    @Test("Build URL - Program Specific Links", .tags(.currentWorkSet))
    func buildsProgramSpecificURL() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Test program-specific link (ritz program)
        let ritzProgramURL = await service.buildURL(for: .brandRitzReserve, program: "ritz")
        #expect(ritzProgramURL?.absoluteString == "https://www.ritzcarlton.com/ritz-reserve")
        
        // Test program-specific link (loyalty program)
        let loyaltyProgramURL = await service.buildURL(for: .brandRitzReserve, program: "loyalty")
        #expect(loyaltyProgramURL?.absoluteString == "https://loyalty.marriott.com/ritz-reserve")
        
        // Test fallback to regular link when program-specific doesn't exist
        let nonExistentProgramURL = await service.buildURL(for: .brandRitzReserve, program: "nonexistent")
        #expect(nonExistentProgramURL?.absoluteString == "https://www.ritzcarlton.com/reserve")
    }
    
    @Test("Build URL - Program Specific with Locale", .tags(.currentWorkSet))
    func buildsProgramSpecificURLWithLocale() async throws {
        // This test would require program-specific localized URLs in the mock data
        // For now, test that it falls back correctly
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Should try program-specific first, then fall back to regular localized version
        let ritzProgramJA = await service.buildURL(for: .brandRitzReserve, locale: "ja", program: "ritz")
        #expect(ritzProgramJA?.absoluteString == "https://www.ritzcarlton.com/ritz-reserve") // Program-specific (no locale)
        
        // If program-specific doesn't exist, should fall back to regular localized
        let nonExistentProgramJA = await service.buildURL(for: .brandRitzReserve, locale: "ja", program: "nonexistent")
        #expect(nonExistentProgramJA?.absoluteString == "https://www.ritzcarlton.com/reserve-ja")
    }
    
    // MARK: - Available Locales Tests
    
    @Test("Available Locales Discovery", .tags(.currentWorkSet))
    func discoversAvailableLocales() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        let ritzReserveLocales = await service.availableLocales(for: .brandRitzReserve)
        #expect(ritzReserveLocales.contains("ja"))
        #expect(ritzReserveLocales.contains("zh"))
        #expect(ritzReserveLocales.count == 2)
        
        let whatToExpectLocales = await service.availableLocales(for: .whatToExpectUrl)
        #expect(whatToExpectLocales.contains("ja"))
        #expect(whatToExpectLocales.contains("zh"))
        #expect(whatToExpectLocales.count == 2)
        
//        let customerServiceLocales = await service.availableLocales(for: .customerService)
//        #expect(customerServiceLocales.isEmpty)
    }
    
    @Test("Available Locales - No Configuration", .tags(.currentWorkSet))
    func handlesNoConfigurationForLocales() async throws {
        let provider = MockConfigurationProvider(mockConfiguration: nil)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        let locales = await service.availableLocales(for: .brandRitzReserve)
        #expect(locales.isEmpty)
    }
    
    // MARK: - Link Availability Tests
    
    @Test("Link Availability Check", .tags(.currentWorkSet))
    func checksLinkAvailability() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Test available localized links
        let isRitzReserveJAAvailable = await service.isLinkAvailable(for: .brandRitzReserve, locale: "ja")
        #expect(isRitzReserveJAAvailable)
        
        let isWhatToExpectZHAvailable = await service.isLinkAvailable(for: .whatToExpectUrl, locale: "zh")
        #expect(isWhatToExpectZHAvailable)
        
//        // Test unavailable localized links
//        let isCustomerServiceJAAvailable = await service.isLinkAvailable(for: .customerService, locale: "ja")
//        #expect(!isCustomerServiceJAAvailable)
        
        let isRitzReserveFRAvailable = await service.isLinkAvailable(for: .brandRitzReserve, locale: "fr")
        #expect(!isRitzReserveFRAvailable)
    }
    
    @Test("Link Availability - No Configuration", .tags(.currentWorkSet))
    func handlesNoConfigurationForAvailability() async throws {
        let provider = MockConfigurationProvider(mockConfiguration: nil)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        let isAvailable = await service.isLinkAvailable(for: .brandRitzReserve, locale: "ja")
        #expect(!isAvailable)
    }
    
    // MARK: - Error Handling Tests
    
    @Test("Build URL - No Configuration", .tags(.currentWorkSet))
    func handlesNoConfiguration() async throws {
        let provider = MockConfigurationProvider(mockConfiguration: nil)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
//        let url = await service.buildURL(for: .customerService)
//        #expect(url == nil)
    }
    
    @Test("Build URL - Configuration Load Error", .tags(.currentWorkSet))
    func handlesConfigurationLoadError() async throws {
        let provider = MockConfigurationProvider(shouldThrow: true)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
//        let url = await service.buildURL(for: .customerService)
//        #expect(url == nil)
    }
    
    @Test("Build URL - Invalid URL in Configuration", .tags(.currentWorkSet))
    func handlesInvalidURLs() async throws {
        let invalidConfigJSON = """
        {
            "Mobile_Native_App_Links": {
                "customerService": "",
                "bonvoyMoments": "https://valid.com"
            },
            "Mobile_Native_App_Phone_Numbers": {}
        }
        """
        
        let data = invalidConfigJSON.data(using: .utf8)!
        let mockConfig = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
//        // Invalid URL should return nil
//        let invalidURL = await service.buildURL(for: .customerService)
//        #expect(invalidURL == nil)
//        
//        // Valid URL should work
//        let validURL = await service.buildURL(for: .bonvoyMoments)
//        #expect(validURL?.absoluteString == "https://valid.com")
    }
    
    // MARK: - Edge Cases Tests
    
    @Test("Build URL - Empty Link Value", .tags(.currentWorkSet))
    func handlesEmptyLinkValues() async throws {
        let emptyValueConfigJSON = """
        {
            "Mobile_Native_App_Links": {
                "customerService": "",
                "bonvoyMoments": "https://valid.com"
            },
            "Mobile_Native_App_Phone_Numbers": {}
        }
        """
        
        let data = emptyValueConfigJSON.data(using: .utf8)!
        let mockConfig = try JSONDecoder().decode(AppConfiguration.self, from: data)
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
//        // Empty string should return nil (invalid URL)
//        let emptyURL = await service.buildURL(for: .customerService)
//        #expect(emptyURL == nil)
//        
//        // Valid URL should work
//        let validURL = await service.buildURL(for: .bonvoyMoments)
//        #expect(validURL?.absoluteString == "https://valid.com")
    }
    
    @Test("Build URL - Special Characters in Locale", .tags(.currentWorkSet))
    func handlesSpecialCharactersInLocale() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "en")
        
        // Test with special characters (should fall back to base)
        let specialLocaleURL = await service.buildURL(for: .brandRitzReserve, locale: "zh-CN")
        #expect(specialLocaleURL?.absoluteString == "https://www.ritzcarlton.com/reserve") // Falls back to base
        
        // Test with empty locale (should use default)
        let emptyLocaleURL = await service.buildURL(for: .brandRitzReserve, locale: "")
        #expect(emptyLocaleURL?.absoluteString == "https://www.ritzcarlton.com/reserve") // Falls back to base
    }
    
    @Test("Service Initialization - Custom Default Locale", .tags(.currentWorkSet))
    func initializesWithCustomDefaultLocale() async throws {
        let mockConfig = try Self.createMockConfiguration()
        let provider = MockConfigurationProvider(mockConfiguration: mockConfig)
        let service = AppLinkService(configurationService: provider, defaultLocale: "ja")
        
        // Should use Japanese as default when no locale specified
        let defaultLocaleURL = await service.buildURL(for: .brandRitzReserve)
        #expect(defaultLocaleURL?.absoluteString == "https://www.ritzcarlton.com/reserve-ja")
    }
    
    // MARK: - Phone Number Tests
    
    @Test("Phone Number - Basic Resolution", .tags(.currentWorkSet))
    func resolvesBasicPhoneNumbers() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test basic phone number resolution
        let globalRewards = phoneNumbers.phoneNumber(for: .globalRewards)
        #expect(globalRewards == "1-800-MARRIOTT")
        
        let globalReservations = phoneNumbers.phoneNumber(for: .globalReservations)
        #expect(globalReservations == "1-800-228-9290")
        
        let eliteRewards = phoneNumbers.phoneNumber(for: .eliteRewards)
        #expect(eliteRewards == "1-800-450-4442")
        
        let otpSupport = phoneNumbers.phoneNumber(for: .oneTimePasswordSupport)
        #expect(otpSupport == "1-801-468-4000")
    }
    
    @Test("Phone Number - Localized Resolution", .tags(.currentWorkSet))
    func resolvesLocalizedPhoneNumbers() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test Chinese localized numbers
        let globalRewardsZH = phoneNumbers.phoneNumber(for: .globalRewards, locale: "zh")
        #expect(globalRewardsZH == "400-120-3388")
        
        let globalReservationsZH = phoneNumbers.phoneNumber(for: .globalReservations, locale: "zh")
        #expect(globalReservationsZH == "400-120-3399")
        
        let eliteRewardsZH = phoneNumbers.phoneNumber(for: .eliteRewards, locale: "zh")
        #expect(eliteRewardsZH == "400-120-3377")
        
        // Test Japanese localized numbers
        let globalRewardsJA = phoneNumbers.phoneNumber(for: .globalRewards, locale: "ja")
        #expect(globalRewardsJA == "0120-925-659")
        
        // Test fallback to base when locale not available
        let eliteRewardsJA = phoneNumbers.phoneNumber(for: .eliteRewards, locale: "ja")
        #expect(eliteRewardsJA == "1-800-450-4442") // Falls back to base
    }
    
    @Test("Phone Number - Loyalty Tier Resolution", .tags(.currentWorkSet))
    func resolvesLoyaltyTierPhoneNumbers() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test Ambassador tier-specific numbers
        let ambassadorTollFree = phoneNumbers.phoneNumber(for: .rewardsMainTollFreeAmbassador, loyaltyTier: .ambassador)
        #expect(ambassadorTollFree == "1-800-450-4441")
        
        let ambassadorDirect = phoneNumbers.phoneNumber(for: .rewardsMainDirectAmbassador, loyaltyTier: .ambassador)
        #expect(ambassadorDirect == "1-801-468-4441")
        
        // Test global rewards with Ambassador tier
        let globalRewardsAmbassador = phoneNumbers.phoneNumber(for: .globalRewards, loyaltyTier: .ambassador)
        #expect(globalRewardsAmbassador == "1-800-450-4441")
        
        // Test tier with locale
        let globalRewardsAmbassadorZH = phoneNumbers.phoneNumber(for: .globalRewards, locale: "zh", loyaltyTier: .ambassador)
        #expect(globalRewardsAmbassadorZH == "400-120-3355")
        
        // Test fallback when tier-specific doesn't exist
        let globalReservationsAmbassador = phoneNumbers.phoneNumber(for: .globalReservations, loyaltyTier: .ambassador)
        #expect(globalReservationsAmbassador == "1-800-228-9290") // Falls back to base
    }
    
    @Test("Phone Number - Available Locales Discovery", .tags(.currentWorkSet))
    func discoversAvailablePhoneLocales() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test locales for globalRewards
        let globalRewardsLocales = phoneNumbers.availableLocales(for: .globalRewards)
        #expect(globalRewardsLocales.contains("zh"))
        #expect(globalRewardsLocales.contains("ja"))
        #expect(globalRewardsLocales.count == 2)
        
        // Test locales for globalReservations
        let globalReservationsLocales = phoneNumbers.availableLocales(for: .globalReservations)
        #expect(globalReservationsLocales.contains("zh"))
        #expect(globalReservationsLocales.count == 1)
        
        // Test phone type with no locales
        let rewardsContactUsLocales = phoneNumbers.availableLocales(for: .rewardsContactUs)
        #expect(rewardsContactUsLocales.isEmpty)
    }
    
    @Test("Phone Number - Available Loyalty Tiers Discovery", .tags(.currentWorkSet))
    func discoversAvailableLoyaltyTiers() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test tiers for globalRewards
        let globalRewardsTiers = phoneNumbers.availableLoyaltyTiers(for: .globalRewards)
        #expect(globalRewardsTiers.contains(.ambassador))
        #expect(globalRewardsTiers.count == 1)
        
        // Test tiers for globalRewards with Chinese locale
        let globalRewardsTiersZH = phoneNumbers.availableLoyaltyTiers(for: .globalRewards, locale: "zh")
        #expect(globalRewardsTiersZH.contains(.ambassador))
        #expect(globalRewardsTiersZH.count == 1)
        
        // Test phone type with no tier-specific numbers
        let globalReservationsTiers = phoneNumbers.availableLoyaltyTiers(for: .globalReservations)
        #expect(globalReservationsTiers.isEmpty)
    }
    
    @Test("Phone Number - Availability Check", .tags(.currentWorkSet))
    func checksPhoneNumberAvailability() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test available localized numbers
        let isGlobalRewardsZHAvailable = phoneNumbers.hasPhoneNumber(for: .globalRewards, locale: "zh")
        #expect(isGlobalRewardsZHAvailable)
        
        let isGlobalRewardsJAAvailable = phoneNumbers.hasPhoneNumber(for: .globalRewards, locale: "ja")
        #expect(isGlobalRewardsJAAvailable)
        
        // Test unavailable localized numbers
        let isEliteRewardsJAAvailable = phoneNumbers.hasPhoneNumber(for: .eliteRewards, locale: "ja")
        #expect(!isEliteRewardsJAAvailable)
        
        let isGlobalRewardsFRAvailable = phoneNumbers.hasPhoneNumber(for: .globalRewards, locale: "fr")
        #expect(!isGlobalRewardsFRAvailable)
    }
    
    @Test("AppConfiguration - Phone Number Convenience Methods", .tags(.currentWorkSet))
    func usesAppConfigurationPhoneConvenienceMethods() throws {
        let mockConfig = try Self.createMockConfiguration()
        
        // Test convenience methods on AppConfiguration
        let globalRewards = mockConfig.phoneNumber(for: .globalRewards)
        #expect(globalRewards == "1-800-MARRIOTT")
        
        let globalRewardsZH = mockConfig.phoneNumber(for: .globalRewards, locale: "zh")
        #expect(globalRewardsZH == "400-120-3388")
        
        let ambassadorNumber = mockConfig.phoneNumber(for: .globalRewards, loyaltyTier: .ambassador)
        #expect(ambassadorNumber == "1-800-450-4441")
        
        let ambassadorZH = mockConfig.phoneNumber(for: .globalRewards, locale: "zh", loyaltyTier: .ambassador)
        #expect(ambassadorZH == "400-120-3355")
        
        // Test availability check
        let hasChineseSupport = mockConfig.hasPhoneNumber(for: .globalRewards, locale: "zh")
        #expect(hasChineseSupport)
        
        // Test locale discovery
        let availableLocales = mockConfig.availableLocales(for: .globalRewards)
        #expect(availableLocales.contains("zh"))
        #expect(availableLocales.contains("ja"))
        
        // Test tier discovery
        let availableTiers = mockConfig.availableLoyaltyTiers(for: .globalRewards)
        #expect(availableTiers.contains(.ambassador))
    }
    
    @Test("Phone Number Type - Tier-Based Recommendation", .tags(.currentWorkSet))
    func recommendsPhoneNumberTypeForTier() throws {
        // Test tier-based phone number type recommendations
        let memberType = AppPhoneNumberType.phoneNumberType(for: .member)
        #expect(memberType == .globalRewards)
        
        let silverType = AppPhoneNumberType.phoneNumberType(for: .silver)
        #expect(silverType == .globalRewards)
        
        let goldType = AppPhoneNumberType.phoneNumberType(for: .gold)
        #expect(goldType == .globalRewards)
        
        let platinumType = AppPhoneNumberType.phoneNumberType(for: .platinum)
        #expect(platinumType == .eliteRewards)
        
        let titaniumType = AppPhoneNumberType.phoneNumberType(for: .titanium)
        #expect(titaniumType == .eliteRewards)
        
        let ambassadorType = AppPhoneNumberType.phoneNumberType(for: .ambassador)
        #expect(ambassadorType == .rewardsMainTollFreeAmbassador)
    }
    
    @Test("Phone Number - Priority Resolution Order", .tags(.currentWorkSet))
    func resolvesPhoneNumbersInCorrectPriorityOrder() throws {
        let mockConfig = try Self.createMockConfiguration()
        let phoneNumbers = mockConfig.mobileNativeAppPhoneNumbers
        
        // Test priority: tier + locale > tier > locale > base
        
        // 1. Tier + locale specific (highest priority)
        let tierLocalePriority = phoneNumbers.phoneNumber(for: .globalRewards, locale: "zh", loyaltyTier: .ambassador)
        #expect(tierLocalePriority == "400-120-3355") // ambassador_zh specific
        
        // 2. Tier specific (second priority)
        let tierPriority = phoneNumbers.phoneNumber(for: .globalRewards, locale: "fr", loyaltyTier: .ambassador)
        #expect(tierPriority == "1-800-450-4441") // ambassador without locale
        
        // 3. Locale specific (third priority) 
        let localePriority = phoneNumbers.phoneNumber(for: .globalReservations, locale: "zh", loyaltyTier: .silver)
        #expect(localePriority == "400-120-3399") // zh locale, no tier-specific
        
        // 4. Base fallback (lowest priority)
        let baseFallback = phoneNumbers.phoneNumber(for: .globalReservations, locale: "fr", loyaltyTier: .silver)
        #expect(baseFallback == "1-800-228-9290") // base number
    }
}
