////
////  SharedLoyaltyInfoTests.swift
////  CommonTests
////
////  Created by Claude on 1/8/25.
////
//
//import Testing
//@testable import Common
//import Foundation
//
//@Suite("SharedLoyaltyInfo Tests")
//struct SharedLoyaltyInfoTests {
//    
//    // MARK: - Initialization Tests
//    
//    @Test("Initialize with all parameters")
//    func initializationWithAllParameters() {
//        let info = SharedLoyaltyInfo(
//            memberNumber: "123456789",
//            currentPointsBalance: 1_000_000,
//            awardsCount: 10,
//            tierLevel: .platinum,
//            tierLevelType: .PLATINUM_ACHIEVER_MEMBER,
//            nightsToNextTier: 25,
//            currentYearNights: 75,
//            lifetimeNights: 500,
//            givenName: "John",
//            surname: "Smith",
//            localGivenName: "约翰",
//            localSurname: "史密斯",
//            languageCode: "zh"
//        )
//        
//        #expect(info.memberNumber == "123456789")
//        #expect(info.currentPointsBalance == 1_000_000)
//        #expect(info.awardsCount == 10)
//        #expect(info.tierLevel == .platinum)
//        #expect(info.tierLevelType == .PLATINUM_ACHIEVER_MEMBER)
//        #expect(info.nightsToNextTier == 25)
//        #expect(info.currentYearNights == 75)
//        #expect(info.lifetimeNights == 500)
//        #expect(info.givenName == "John")
//        #expect(info.surname == "Smith")
//        #expect(info.localGivenName == "约翰")
//        #expect(info.localSurname == "史密斯")
//        #expect(info.languageCode == "zh")
//    }
//    
//    @Test("Initialize with minimal parameters")
//    func initializationWithMinimalParameters() {
//        let info = SharedLoyaltyInfo(
//            memberNumber: "987654321",
//            currentPointsBalance: 0,
//            awardsCount: 0,
//            tierLevel: .member,
//            tierLevelType: .BASIC_MRD_MEMBER,
//            nightsToNextTier: nil,
//            currentYearNights: nil,
//            lifetimeNights: nil,
//            givenName: "Jane",
//            surname: "Doe"
//        )
//        
//        #expect(info.memberNumber == "987654321")
//        #expect(info.currentPointsBalance == 0)
//        #expect(info.awardsCount == 0)
//        #expect(info.tierLevel == .member)
//        #expect(info.tierLevelType == .BASIC_MRD_MEMBER)
//        #expect(info.nightsToNextTier == nil)
//        #expect(info.currentYearNights == nil)
//        #expect(info.lifetimeNights == nil)
//        #expect(info.givenName == "Jane")
//        #expect(info.surname == "Doe")
//        #expect(info.localGivenName == nil)
//        #expect(info.localSurname == nil)
//        #expect(info.languageCode == nil)
//    }
//    
//    // MARK: - Name Formatting Tests
//    
//    @Suite("Name Formatting")
//    struct NameFormattingTests {
//        
//        @Test("Format name with English locale")
//        func formattedNameWithEnglishLocale() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "John",
//                surname: "Smith"
//            )
//            
//            let formattedName = info.formattedName(for: Locale(identifier: "en_US"))
//            #expect(formattedName.contains("John"))
//            #expect(formattedName.contains("Smith"))
//        }
//        
//        @Test("Format name with Chinese locale and localized names")
//        func formattedNameWithChineseLocaleAndLocalizedNames() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "Kang",
//                surname: "Liu",
//                localGivenName: "康",
//                localSurname: "刘",
//                languageCode: "zh"
//            )
//            
//            // Test with Chinese locale - should use localized names
//            let chineseName = info.formattedName(for: Locale(identifier: "zh_CN"))
//            #expect(chineseName.contains("康") || chineseName.contains("刘"))
//            
//            // Test with English locale - should use romanized names
//            let englishName = info.formattedName(for: Locale(identifier: "en_US"))
//            #expect(englishName.contains("Kang") || englishName.contains("Liu"))
//        }
//        
//        @Test("Format name with partial localization")
//        func formattedNameWithPartialLocalization() {
//            // Test when only language code is provided but no localized names
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "John",
//                surname: "Smith",
//                languageCode: "zh"
//            )
//            
//            // Should fall back to English names even with Chinese locale
//            let chineseName = info.formattedName(for: Locale(identifier: "zh_CN"))
//            #expect(chineseName.contains("John") || chineseName.contains("Smith"))
//        }
//        
//        @Test("Format name with nil locale uses current locale")
//        func formattedNameWithNilLocale() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "John",
//                surname: "Smith"
//            )
//            
//            // Should use current locale when nil
//            let formattedName = info.formattedName(for: nil)
//            #expect(!formattedName.isEmpty)
//            #expect(formattedName.contains("John") || formattedName.contains("Smith"))
//        }
//        
//        @Test("Short formatted name")
//        func shortFormattedName() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "John",
//                surname: "Smith"
//            )
//            
//            let shortName = info.shortFormattedName(for: Locale(identifier: "en_US"))
//            #expect(!shortName.isEmpty)
//            // Short format might be initials or abbreviated
//            #expect(shortName.count <= info.formattedName(for: Locale(identifier: "en_US")).count)
//        }
//        
//        @Test("Short formatted name with Chinese locale")
//        func shortFormattedNameWithChineseLocale() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "Kang",
//                surname: "Liu",
//                localGivenName: "康",
//                localSurname: "刘",
//                languageCode: "zh"
//            )
//            
//            let shortName = info.shortFormattedName(for: Locale(identifier: "zh_CN"))
//            #expect(!shortName.isEmpty)
//        }
//    }
//    
//    // MARK: - Mock Data Tests
//    
//    @Suite("Mock Data")
//    struct MockDataTests {
//        
//        @Test("Standard mock data")
//        func mockData() {
//            let mock = SharedLoyaltyInfo.mock
//            
//            #expect(mock.memberNumber == "123456789")
//            #expect(mock.currentPointsBalance == 8_923_190)
//            #expect(mock.awardsCount == 25)
//            #expect(mock.tierLevel == .gold)
//            #expect(mock.tierLevelType == .GOLD_LIFETIME_MEMBER)
//            #expect(mock.nightsToNextTier == 38)
//            #expect(mock.currentYearNights == 12)
//            #expect(mock.lifetimeNights == 250)
//            #expect(mock.givenName == "John")
//            #expect(mock.surname == "Doe")
//            #expect(mock.localGivenName == nil)
//            #expect(mock.localSurname == nil)
//            #expect(mock.languageCode == nil)
//        }
//        
//        @Test("Chinese mock data")
//        func mockChineseData() {
//            let mock = SharedLoyaltyInfo.mockChinese
//            
//            #expect(mock.memberNumber == "987654321")
//            #expect(mock.currentPointsBalance == 6_894_573)
//            #expect(mock.awardsCount == 25)
//            #expect(mock.tierLevel == .platinum)
//            #expect(mock.tierLevelType == .PLATINUM_LIFETIME_MEMBER)
//            #expect(mock.nightsToNextTier == nil)
//            #expect(mock.currentYearNights == 50)
//            #expect(mock.lifetimeNights == 500)
//            #expect(mock.givenName == "Kang")
//            #expect(mock.surname == "Liu")
//            #expect(mock.localGivenName == "康")
//            #expect(mock.localSurname == "刘")
//            #expect(mock.languageCode == "zh")
//        }
//    }
//    
//    // MARK: - Tier Level Tests
//    
//    @Test("Various tier levels", arguments: [
//        (LoyaltyTier.member, LoyaltyTierLevelType.BASIC_MRD_MEMBER),
//        (.silver, .SILVER_ACHIEVER_MEMBER),
//        (.gold, .GOLD_ACHIEVER_MEMBER),
//        (.platinum, .PLATINUM_ACHIEVER_MEMBER),
//        (.titanium, .TITANIUM_ACHIEVER_MEMBER),
//        (.ambassador, .AMBASSADOR_ACHIEVER_MEMBER)
//    ])
//    func variousTierLevels(tier: LoyaltyTier, tierType: LoyaltyTierLevelType) {
//        let info = SharedLoyaltyInfo(
//            memberNumber: "123",
//            currentPointsBalance: 0,
//            awardsCount: 0,
//            tierLevel: tier,
//            tierLevelType: tierType,
//            givenName: "Test",
//            surname: "User"
//        )
//        
//        #expect(info.tierLevel == tier)
//        #expect(info.tierLevelType == tierType)
//    }
//    
//    @Test("Lifetime tier types", arguments: [
//        LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER,
//        .GOLD_LIFETIME_MEMBER,
//        .PLATINUM_LIFETIME_MEMBER,
//        .TITANIUM_LIFETIME_ELITE_MEMBER
//    ])
//    func lifetimeTiers(tierType: LoyaltyTierLevelType) {
//        let info = SharedLoyaltyInfo(
//            memberNumber: "123",
//            currentPointsBalance: 0,
//            awardsCount: 0,
//            tierLevel: .platinum, // Example tier
//            tierLevelType: tierType,
//            givenName: "Test",
//            surname: "User"
//        )
//        
//        #expect(info.tierLevelType == tierType)
//    }
//    
//    // MARK: - Edge Cases
//    
//    @Suite("Edge Cases")
//    struct EdgeCaseTests {
//        
//        @Test("Large points balance")
//        func largePointsBalance() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: Int.max,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                givenName: "Test",
//                surname: "User"
//            )
//            
//            #expect(info.currentPointsBalance == Int.max)
//        }
//        
//        @Test("Zero and empty values")
//        func zeroValues() {
//            let info = SharedLoyaltyInfo(
//                memberNumber: "",
//                currentPointsBalance: 0,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                nightsToNextTier: 0,
//                currentYearNights: 0,
//                lifetimeNights: 0,
//                givenName: "",
//                surname: ""
//            )
//            
//            #expect(info.memberNumber == "")
//            #expect(info.currentPointsBalance == 0)
//            #expect(info.awardsCount == 0)
//            #expect(info.nightsToNextTier == 0)
//            #expect(info.currentYearNights == 0)
//            #expect(info.lifetimeNights == 0)
//            #expect(info.givenName == "")
//            #expect(info.surname == "")
//        }
//        
//        @Test("Negative nights values are allowed")
//        func negativeNights() {
//            // Some systems might use negative values to indicate special cases
//            let info = SharedLoyaltyInfo(
//                memberNumber: "123",
//                currentPointsBalance: 100,
//                awardsCount: 0,
//                tierLevel: .member,
//                tierLevelType: .BASIC_MRD_MEMBER,
//                nightsToNextTier: -1,
//                currentYearNights: -1,
//                lifetimeNights: -1,
//                givenName: "Test",
//                surname: "User"
//            )
//            
//            #expect(info.nightsToNextTier == -1)
//            #expect(info.currentYearNights == -1)
//            #expect(info.lifetimeNights == -1)
//        }
//    }
//    
//    // MARK: - Sendable Conformance
//    
//    @Test("Sendable conformance")
//    func sendableConformance() async {
//        // This test verifies that SharedLoyaltyInfo conforms to Sendable
//        // The actual test is at compile time, but we can verify usage
//        let info = SharedLoyaltyInfo.mock
//        
//        // Should compile without warnings about Sendable
//        await withTaskGroup(of: Void.self) { group in
//            group.addTask {
//                let _ = info.memberNumber
//            }
//            group.addTask {
//                let _ = info.currentPointsBalance
//            }
//        }
//        
//        #expect(info.memberNumber == "123456789")
//    }
//}
