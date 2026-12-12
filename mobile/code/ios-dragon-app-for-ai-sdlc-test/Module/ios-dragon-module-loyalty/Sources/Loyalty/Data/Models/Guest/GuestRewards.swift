//
//  GuestRewards.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation
import Common
import MBoxes

struct GuestRewards: Sendable, Codable {
    let number: String
    let currentPointsBalance: Int
    let currencyCode: String
    let currencyDescription: String
    
    let totalRevenue: Int
    let enrollmentDate: Date
    let datePointsExpire: Date?
    let lastQualifyingActivityDate: Date?
    
    var eliteLifetimeCode: String?
    var eliteLifetimeDescription: String?
    var eliteLifetimeNights: Int
    var eliteNightsToAchieve: Int
    var eliteNightsToRenewCurrent: Int
    var eliteTenure: [EliteTenure]
    
    var nextLevelTypeDescription: String?
    var nextLevelTypeCode: String?
    
    var isExempt: Bool
    
    var achieveLevelReasonCode: String?
    
    var loyaltyTier: LoyaltyTier = .member
    var loyaltyTierLevelType: LoyaltyTierLevelType = .BASIC_MRD_MEMBER
    var rewardsLevel: RewardsLevel? = nil
    var ambassadorContactInfo: AmbassadorContactInfo?
    
    var partners: [LoyaltyPartner] = []
    
    var nextEliteLifetimeLevel: LoyaltyTierLevelType? {
        if isTianiumLifeTimeConsumer || isPlatinumLifeTimeConsumer {
            return nil
        }
        if isGoldLifeTimeConsumer {
            return LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER
        }
        if isSilverLifeTimeConsumer {
            return LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER
        }

        return LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER
    }
    
    var isBasicLifeTimeConsumer: Bool {
        guard let nextEliteLifetimeLevel: LoyaltyTierLevelType else { return false }
        return nextEliteLifetimeLevel == LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER
    }

    var isSilverLifeTimeConsumer: Bool {
        eliteLifetimeCode == LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER.rawValue
    }

    var isGoldLifeTimeConsumer: Bool {
        eliteLifetimeCode == LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER.rawValue
    }
    
    var isTianiumLifeTimeConsumer: Bool {
        eliteLifetimeCode == LoyaltyTierLevelType.TITANIUM_LIFETIME_ELITE_MEMBER.rawValue
    }

    var isPlatinumLifeTimeConsumer: Bool {
        eliteLifetimeCode == LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER.rawValue
    }

    var isPlatinumConsumerOrHigher: Bool {
        loyaltyTier == .platinum || loyaltyTier == .ambassador || loyaltyTier == .titanium
    }
    
    var isSilverConsumer: Bool {
        loyaltyTier == .silver
    }
    
    var isGoldConsumer: Bool {
        loyaltyTier == .gold
    }
    
    var isRenewing: Bool {
        eliteNightsToRenewCurrent > 0 && !isLifetimeStatusCurrentLevel
    }
    
    var isLifetimeStatusCurrentLevel: Bool {
        switch (loyaltyTier, eliteLifetimeCode) {
        case
            (.silver, LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER.rawValue),
            (.gold, LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER.rawValue),
            (.platinum, LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER.rawValue),
            (.titanium, LoyaltyTierLevelType.TITANIUM_LIFETIME_ELITE_MEMBER.rawValue):
            true
        default:
            false
        }
    }
    
    @MainActor
    var isRenewingCurrentLevel: Bool {
        let requiredRevenue: Int = loyaltyTier.requiredRevenue ?? 0
        guard requiredRevenue > 0 else { return isRenewing }
        
        let hasMetRequiredRevenue = totalRevenue >= requiredRevenue
        return !hasMetRequiredRevenue || isRenewing
    }
    
    @MainActor
    var remainingRevenue: Int {
        let requiredRevenue: Int = switch loyaltyTier {
        case .ambassador:
                loyaltyTier.requiredRevenue ?? 0
            default:
                LoyaltyTierLevelType(rawValue: nextLevelTypeCode ?? "")?.loyaltyTier.requiredRevenue ?? 0
        }

        return max(0, requiredRevenue - totalRevenue)
    }
}

struct LoyaltyPartner: Codable {
    var partnerCode: String
    var account: String
}

struct EliteTenure: Codable {
    var code: String
    var years: Int
}

struct AmbassadorContactInfo: Codable {
    var emailAddress: String?
    var name: String?
    var phoneNumber: String?
    var workSchedule: String?
}

struct AmbassadorContactBoxPhoneInfo: MboxComponent {
    var callToActionText: String?
    var callToActionText2: String?
    var metaTags: String?
}

struct MoreExperiencesItem: MboxComponent, Hashable {
    var headlineText: String?
    var bodyText: String?
    var imageURL: URL?
    var destinationURL: URL?
    var offerTag: String?
    var analyticsName: String?
    var category: String?
    var metaTags: String?
    var callToActionText: String?
    var offerExpirationDate: Date?

    var isExpired: Bool {
        (offerExpirationDate ?? .distantFuture) < Date.now
    }

    var tracking: Tracking? {
        .init(analyticsName: analyticsName, analyticsCategory: category, metaTags: metaTags)
    }
}

extension Tracking: Hashable {
    public static func == (lhs: Tracking, rhs: Tracking) -> Bool {
        lhs.analyticsName == rhs.analyticsName &&
        lhs.analyticsCategory == rhs.analyticsCategory &&
        lhs.metaTags == rhs.metaTags
    }
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(analyticsName)
        hasher.combine(analyticsCategory)
        hasher.combine(metaTags)
    }
}

struct OutSignedPointsItem: MboxComponent, Hashable, Identifiable {
    let id: UUID = .init()
    var tracking: Tracking?
    var imageURL: String?
    var headlineText: String?
    var bodyText: String?
    var category: String?
    var destinationURL: String?
    var offerExpirationDate: String?
    
    /**
     {
        "tracking": {
           "analyticsName": "AccountSignoutRedeem",
           "analyticsCategory": "loyalty",
           "metaTags": "iOS-AccountSignoutRedeem"
         },
        "imageURL": "https://cache.marriott.com/is/image/marriotts7prod/si-oolgs-couple-boardwalk-41519:Wide-Hor",
        "headlineText": "使用积分在参与计划的地点兑换住宿、难忘体验及更多精彩",
        "category": "loyalty",
        "destinationURL": "https://www.marriott.com.cn/loyalty/redeem.mi",
        "offerExpirationDate": "2030-12-31T10:59:00-05:00"
    }
    */
    static var defaultRedeemedPoint: OutSignedPointsItem {
        .init(
            tracking: .init(analyticsName: "AccountSignoutRedeem", analyticsCategory: "loyalty", metaTags: "iOS-AccountSignoutRedeem"),
            imageURL: "https://cache.marriott.com/is/image/marriotts7prod/si-oolgs-couple-boardwalk-41519:Wide-Hor",
            headlineText: LocalizedStringResource.LoggedOut.loggedOutRedeemPointDefaultItemTitle.toString(),
            category: "loyalty",
            destinationURL: "https://www.marriott.com.cn/loyalty/redeem.mi",
            offerExpirationDate: "2030-12-31T10:59:00-05:00")
    }
    /**
    {
        "tracking": {
        "analyticsName": "AccountSignoutEarn",
        "analyticsCategory": "loyalty",
        "metaTags": "iOS-AccountSignoutEarn"
        },
        "imageURL": "https://cache.marriott.com/content/dam/marriott-renditions/dm-static-renditions/bonvoy/apec/en_us/photo/11-2021-photoshoot/limited/assets/bonvoy-seasonal-dining-10669-classic-hor.jpg",
        "headlineText": "通过住宿、美食、旅行等多样方式赚取积分，更快获享免费住宿及尊贵会籍",
        "category": "loyalty",
        "destinationURL": "https://www.marriott.com.cn/loyalty/earn.mi",
        "offerExpirationDate": "2030-12-31T10:59:00-05:00"
    }
    */
    static var defaultEarnedPoint: OutSignedPointsItem {
        .init(tracking: .init(analyticsName: "AccountSignoutEarn", analyticsCategory: "loyalty", metaTags: "iOS-AccountSignoutEarn"),
        imageURL: AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/bonvoy/apec/en_us/photo/11-2021-photoshoot/limited/assets/bonvoy-seasonal-dining-10669-classic-hor.jpg",
        headlineText: LocalizedStringResource.LoggedOut.loggedOutEarnPointDefaultItemTitle.toString(),
        category: "loyalty",
        destinationURL: "https://www.marriott.com.cn/loyalty/earn.mi",
        offerExpirationDate: "2030-12-31T10:59:00-05:00")
    }
}

// MARK: - Sample Data
extension GuestRewards: Samplable {
    static var sample: Self {
        
        .init(
            number: "1234567890",
            currentPointsBalance: 12345,
            currencyCode: "HP",
            currencyDescription: "Loyalty Points",
            totalRevenue: 12345,
            enrollmentDate: Date(),
            datePointsExpire: Date().adding(.year, value: 2),
            lastQualifyingActivityDate: Date().adding(.day, value: -33),
            eliteLifetimeNights: 11,
            eliteNightsToAchieve: 9,
            eliteNightsToRenewCurrent: 10,
            eliteTenure: [EliteTenure(code: "elite-silver-tenure", years: 1)],
            isExempt: false,
            achieveLevelReasonCode: "UP",
            ambassadorContactInfo: nil
        )
    }
}
