//
//  SharedLoyaltyInfo.swift
//  Common
//
//  Created by Bain Kennedy on 8/6/25.
//

import Foundation

// MARK: - Nightly Upgrade Award Detail

/// Represents a bucket of nightly upgrade awards with the same expiration date
public struct NightlyUpgradeAwardDetail: Sendable, Equatable {
    public let count: Int
    public let expirationDate: Date

    public init(count: Int, expirationDate: Date) {
        self.count = count
        self.expirationDate = expirationDate
    }
}

public protocol GuestAwardProtocol: Sendable, Identifiable, Codable, Equatable {
    var expires: Date { get }
    var name: String { get }
}

// MARK: - Shared Loyalty Info

/// Shared loyalty information that can be passed between modules
/// This struct contains essential loyalty data that other modules (like Shop) might need
public struct SharedLoyaltyInfo: Sendable, Equatable {
    public let altCustomerId: String
    public let memberNumber: String
    public let currentPointsBalance: Int
    public let freeNightAwardsCount: Int
    public let nightlyUpgradeAwardsCount: Int
    public let nightlyUpgradeAwardDetails: [NightlyUpgradeAwardDetail]
    public let certificates: String?
    public let tierLevel: LoyaltyTier
    public let tierLevelType: LoyaltyTierLevelType
    public let rewardsLevel: RewardsLevel?
    public let activeBenefitCount: Int
    public let nightsToNextTier: Int?
    public let currentYearNights: Int?
    public let lifetimeNights: Int?

    // Name components for proper localization
    public let givenName: String
    public let surname: String
    public let localGivenName: String?
    public let localSurname: String?
    public let contactInfo: GuestContactInfo?
    public let languageCode: String?
    public let birthday: String?
    public let hasRenewed: Bool?
    public let enrollmentDate: Date
    
    public let memberCountry: String?
    public let memberState: String?
    public let isTransacationalPushOn: Bool
    public let countOfPhones: Int
    
    public var awardsCount: Int {
        return freeNightAwardsCount + nightlyUpgradeAwardsCount
    }

    /// Returns the number of nightly upgrade awards that have not expired by the given date
    public func nightlyUpgradeAwardsValid(through date: Date) -> Int {
        nightlyUpgradeAwardDetails
            .filter { $0.expirationDate >= date }
            .reduce(0) { $0 + $1.count }
    }

    public let promoCodeWithStatus: String?
    
    public init(
        altCustomerId: String,
        memberNumber: String,
        currentPointsBalance: Int,
        freeNightAwardsCount: Int,
        nightlyUpgradeAwardsCount: Int,
        nightlyUpgradeAwardDetails: [NightlyUpgradeAwardDetail],
        certificates: String?,
        tierLevel: LoyaltyTier,
        tierLevelType: LoyaltyTierLevelType,
        rewardsLevel: RewardsLevel? = nil,
        activeBenefitCount: Int = 0,
        nightsToNextTier: Int? = nil,
        currentYearNights: Int? = nil,
        lifetimeNights: Int? = nil,
        givenName: String,
        surname: String,
        localGivenName: String? = nil,
        localSurname: String? = nil,
        contactInfo: GuestContactInfo? = nil,
        languageCode: String? = nil,
        birthday: String? = nil,
        hasRenewed: Bool? = nil,
        enrollmentDate: Date,
        promoCodeWithStatus: String?,
        memberCountry: String?,
        memberState: String?,
        isTransacationalPushOn: Bool,
        countOfPhones: Int
    ) {
        self.altCustomerId = altCustomerId
        self.memberNumber = memberNumber
        self.currentPointsBalance = currentPointsBalance
        self.freeNightAwardsCount = freeNightAwardsCount
        self.nightlyUpgradeAwardsCount = nightlyUpgradeAwardsCount
        self.nightlyUpgradeAwardDetails = nightlyUpgradeAwardDetails
        self.certificates = certificates
        self.tierLevel = tierLevel
        self.tierLevelType = tierLevelType
        self.rewardsLevel = rewardsLevel
        self.activeBenefitCount = activeBenefitCount
        self.nightsToNextTier = nightsToNextTier
        self.currentYearNights = currentYearNights
        self.lifetimeNights = lifetimeNights
        self.givenName = givenName
        self.surname = surname
        self.localGivenName = localGivenName
        self.localSurname = localSurname
        self.contactInfo = contactInfo
        self.languageCode = languageCode
        self.birthday = birthday
        self.hasRenewed = hasRenewed
        self.enrollmentDate = enrollmentDate
        self.promoCodeWithStatus = promoCodeWithStatus
        self.memberCountry = memberCountry
        self.memberState = memberState
        self.isTransacationalPushOn = isTransacationalPushOn
        self.countOfPhones = countOfPhones
    }
    
    /// Formats the member name based on the provided locale
    /// Uses PersonNameComponentsFormatter to properly handle name ordering for different locales
    /// - Parameter locale: The locale to use for formatting. Defaults to current locale.
    /// - Returns: A properly formatted name string for the given locale
    public func formattedName(for locale: Locale? = nil) -> String {
        var components = PersonNameComponents()
        let targetLocale = locale ?? Locale.current
        
        // Use localized names if available and locale matches the language code
        if let localGivenName = localGivenName,
           let localSurname = localSurname,
           let languageCode = languageCode,
           targetLocale.identifier.hasPrefix(languageCode) {
            components.givenName = localGivenName
            components.familyName = localSurname
        } else {
            components.givenName = givenName
            components.familyName = surname
        }
        
        let formatter = PersonNameComponentsFormatter()
        formatter.locale = targetLocale
        return formatter.string(from: components)
    }
    
    /// Returns a short formatted name (e.g., for compact displays)
    public func shortFormattedName(for locale: Locale? = nil) -> String {
        var components = PersonNameComponents()
        let targetLocale = locale ?? Locale.current
        
        // Use localized names if available and locale matches
        if let localGivenName = localGivenName,
           let localSurname = localSurname,
           let languageCode = languageCode,
           targetLocale.identifier.hasPrefix(languageCode) {
            components.givenName = localGivenName
            components.familyName = localSurname
        } else {
            components.givenName = givenName
            components.familyName = surname
        }
        
        let formatter = PersonNameComponentsFormatter()
        formatter.locale = targetLocale
        formatter.style = .short
        return formatter.string(from: components)
    }
}

// MARK: - Mock Data for Testing
public extension SharedLoyaltyInfo {
    static var mock: SharedLoyaltyInfo {
        SharedLoyaltyInfo(
            altCustomerId: "A1123.U1",
            memberNumber: "123456789",
            currentPointsBalance: 8_923_190,
            freeNightAwardsCount: 15,
            nightlyUpgradeAwardsCount: 10,
            nightlyUpgradeAwardDetails: [
                NightlyUpgradeAwardDetail(count: 5, expirationDate: Date.now.advanced(by: 60 * 60 * 24 * 90)),
                NightlyUpgradeAwardDetail(count: 5, expirationDate: Date.now.advanced(by: 60 * 60 * 24 * 180))
            ],
            certificates: "",
            tierLevel: .gold,
            tierLevelType: .GOLD_LIFETIME_MEMBER,
            rewardsLevel: .gold,
            nightsToNextTier: 38,
            currentYearNights: 12,
            lifetimeNights: 250,
            givenName: "John",
            surname: "Doe",
            enrollmentDate: Date.now.advanced(by: -100),
            promoCodeWithStatus: nil,
            memberCountry: nil,
            memberState: nil,
            isTransacationalPushOn: false,
            countOfPhones: 0
        )
    }

    static var mockChinese: SharedLoyaltyInfo {
        SharedLoyaltyInfo(
            altCustomerId: "A1123.U1",
            memberNumber: "987654321",
            currentPointsBalance: 6_894_573,
            freeNightAwardsCount: 15,
            nightlyUpgradeAwardsCount: 10,
            nightlyUpgradeAwardDetails: [
                NightlyUpgradeAwardDetail(count: 5, expirationDate: Date.now.advanced(by: 60 * 60 * 24 * 90)),
                NightlyUpgradeAwardDetail(count: 5, expirationDate: Date.now.advanced(by: 60 * 60 * 24 * 180))
            ],
            certificates: "",
            tierLevel: .platinum,
            tierLevelType: .PLATINUM_LIFETIME_MEMBER,
            rewardsLevel: .platinum,
            nightsToNextTier: nil,
            currentYearNights: 50,
            lifetimeNights: 500,
            givenName: "Kang",
            surname: "Liu",
            localGivenName: "康",
            localSurname: "刘",
            languageCode: "zh",
            enrollmentDate: Date.now.advanced(by: -100),
            promoCodeWithStatus: nil,
            memberCountry: nil,
            memberState: nil,
            isTransacationalPushOn: false,
            countOfPhones: 0
        )
    }
}

public struct GuestContactInfo: Sendable, Equatable {
    public let phoneNo: String
    public let email: String
    public let alternativeEmail: String?
    public let address: Address

    public init(phoneNo: String, email: String, alternativeEmail: String? = nil, address: Address) {
        self.phoneNo = phoneNo
        self.alternativeEmail = alternativeEmail
        self.email = email
        self.address = address
    }

    public struct Address: Sendable, Equatable {
        public let city: String
        public let province: String
        public let line1: String?
        public let line2: String?
        public let postalCode: String?
        public let countryCode: String?

        public init(city: String, province: String, line1: String?, line2: String?, postalCode: String?, countryCode: String?) {
            self.city = city
            self.province = province
            self.line1 = line1
            self.line2 = line2
            self.postalCode = postalCode
            self.countryCode = countryCode
        }
    }
}

public extension SharedLoyaltyInfo {
    
    var daysSinceJoining: String? {
        Date.daysBetweenDates(start: enrollmentDate, end: Date())
            .flatMap { $0 >= 0 ? $0 : nil }
            .map { String($0) }
    }
}
