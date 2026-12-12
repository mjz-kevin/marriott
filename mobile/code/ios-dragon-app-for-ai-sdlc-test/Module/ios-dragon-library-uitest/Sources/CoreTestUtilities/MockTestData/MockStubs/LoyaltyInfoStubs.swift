//
//  LoyaltyStubs.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/27/25.
//

import Foundation

// Tier Level
public enum TierLevel: String, CaseIterable {
    case member = "R"
    case silver = "S"
    case gold = "G"
    case platinum = "P"
    
    var description: String {
        switch self {
        case .member: return "基本"
        case .silver: return "银卡"
        case .gold: return "黄金"
        case .platinum: return "白金"
        }
    }
    
    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
            "description": description
        ]
    }
}

// Tier Level Type
public enum TierLevelType: String, CaseIterable {
    case mrdMember = "MRD"
    case mgdMember = "MGD"
    
    case silverLifetimeMember = "SLR"
    case silverMember = "SAC"
    
    case goldLifetimeMember = "GLR"
    case goldMember = "GAC"
    
    case platinumLifetimeMember = "PLR"
    case platinumMember = "PAC"
    
    case titaniumMember = "PPC"
    case titaniumLifetimeMember = "PL7"
    
    case ambassadorMember = "PFS"
    case ambassadorReferralMember = "PFR"
    
    var description: String {
        switch self {
        case .mrdMember, .mgdMember: return "会员"
        case .silverMember: return "尊贵银卡会员"
        case .silverLifetimeMember: return "尊贵银卡终生会员"
        case .goldMember: return "尊贵金卡会员"
        case .goldLifetimeMember: return "尊贵金卡终生会员"
        case .platinumMember: return "尊贵金卡"
        case .platinumLifetimeMember: return "尊贵白金卡终生会员"
        case .titaniumMember: return "尊贵钛金卡会员"
        case .titaniumLifetimeMember: return "尊贵钛卡终生会员"
        case .ambassadorMember, .ambassadorReferralMember: return "尊贵大使会员"
        }
    }
    
    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
            "description": description
        ]
    }
}


// Elite Tenure
public enum EliteTenureType: String, CaseIterable {
    case silverElite = "elite-silver-tenure"
    case goldElite = "elite-gold-tenure"
    case platinumElite = "elite-platinum-tenure"
    
    var description: String {
        switch self {
        case .silverElite: return "尊贵级别银卡永久会籍"
        case .goldElite: return "尊贵级别金卡永久会籍"
        case .platinumElite: return "尊贵级别白金卡永久会籍"
        }
    }
}

public struct TenureDetail {
    let years: Int
    let code: EliteTenureType
    
    public init(years: Int, code: EliteTenureType) {
        self.years = years
        self.code = code
    }
    
    var tenure: [String: Any] {
        return [
            "__typename": "RewardEliteLevelTenureType",
            "years": years,
            "code": code.rawValue,
            "description": code.description
        ]
    }
}

public struct RewardsScenario {
    let achieveLevelReasonCode: String
    //    let lifetimePoints: Int?
    let currentPointBalance: Int
    let datePointsExpire: String
    let enrollmentDate: String
    let lastQualifyingActivityDate: String
    let eliteLifetimeNights: Int
    let eliteNightsToAchieveNext: Int
    let eliteNightsToRenewCurrent: Int
    let tierLevel: TierLevel
    let nextTierLevel: TierLevel
    let tierLevelType: TierLevelType
    let nextTierLevelType: TierLevelType
    let tenureDetails: [TenureDetail]?
    let eliteLifetimeLevel: TierLevelType?
    let totalRevenue: Int?
    
    public init(
        achieveLevelReasonCode: String = "UP",
        //        lifetimePoints: Int? = nil,
        currentPointBalance: Int = 0,
        datePointsExpire: String = "2027-05-12",
        enrollmentDate: String = "2025-05-12",
        lastQualifyingActivityDate: String = "2025-05-12",
        eliteLifetimeNights: Int = 4,
        eliteNightsToAchieveNext: Int = 71,
        eliteNightsToRenewCurrent: Int = 46,
        tierLevel: TierLevel = .member,
        nextTierLevel: TierLevel = .silver,
        tierLevelType: TierLevelType = .mrdMember,
        nextTierLevelType: TierLevelType = .silverMember,
        tenureDetails: [TenureDetail] = [],
        eliteLifetimeLevel: TierLevelType? = nil,
        totalRevenue: Int? = nil) {
            self.achieveLevelReasonCode = achieveLevelReasonCode
            //        self.lifetimePoints = lifetimePoints
            self.currentPointBalance = currentPointBalance
            self.datePointsExpire = datePointsExpire
            self.enrollmentDate = enrollmentDate
            self.lastQualifyingActivityDate = lastQualifyingActivityDate
            self.eliteLifetimeNights = eliteLifetimeNights
            self.eliteNightsToAchieveNext = eliteNightsToAchieveNext
            self.eliteNightsToRenewCurrent = eliteNightsToRenewCurrent
            self.tierLevel = tierLevel
            self.nextTierLevel = nextTierLevel
            self.tierLevelType = tierLevelType
            self.nextTierLevelType = nextTierLevelType
            self.tenureDetails = tenureDetails
            self.eliteLifetimeLevel = eliteLifetimeLevel
            self.totalRevenue = totalRevenue
        }
    
    func buildRewards() -> [String: Any] {
        let level = tierLevel.lookup
        let levelType = tierLevelType.lookup
        let nextlevel = tierLevel.lookup
        let nextLevelType = tierLevelType.lookup
        let eliteLifetime: Any = eliteLifetimeLevel?.lookup ?? NSNull()
        let tenureData = tenureDetails?.map { $0.tenure } ?? []
        
        let currency: [String: Any] = [
            "__typename": "Lookup",
            "code": "HP",
            "description": "积分"
        ]
        
        let programs: [[String: Any]] = [
            [
                "__typename": "RewardProgramType",
                "code": "HGA",
                "description": "万豪旅享家"
            ]
        ]
        
        let eliteTenure: [String: Any] = [
            "__typename": "RewardEliteTenure",
            "details": tenureData
        ]
        
        var rewards: [String: Any] = [:]
        rewards["__typename"] = "Rewards"
        rewards["achieveLevelReasonCode"] = achieveLevelReasonCode
        rewards["number"] = "590832236"
        rewards["lifetimePoints"] = NSNull()
        rewards["currentPointBalance"] = currentPointBalance
        rewards["currentPointsBalanceDistribution"] = NSNull()
        rewards["currency"] = currency
        rewards["programs"] = programs
        rewards["encryptedNumber"] = NSNull()
        rewards["level"] = level
        rewards["levelType"] = levelType
        rewards["nextLevel"] = nextlevel
        rewards["nextLevelType"] = nextLevelType
        rewards["totalRevenue"] = totalRevenue ?? NSNull()
        rewards["otpOverride"] = NSNull()
        rewards["partners"] = []
        rewards["enrollmentDate"] = enrollmentDate
        rewards["eliteLifetimeLevel"] = eliteLifetime
        rewards["datePointsExpire"] = datePointsExpire
        rewards["lastQualifyingActivityDate"] = lastQualifyingActivityDate
        rewards["eliteLifetimeNights"] = eliteLifetimeNights
        rewards["eliteNightsToAchieveNext"] = eliteNightsToAchieveNext
        rewards["eliteNightsToRenewCurrent"] = eliteNightsToRenewCurrent
        rewards["fiveStar"] = NSNull()
        rewards["vistanaPointsExpired"] = NSNull()
        rewards["isExempt"] = false
        rewards["eliteTenure"] = eliteTenure
        rewards["ambassadorInfo"] = NSNull()
        
        return rewards
    }
}
