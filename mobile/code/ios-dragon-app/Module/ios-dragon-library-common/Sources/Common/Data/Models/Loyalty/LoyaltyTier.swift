
//  LoyaltyTier.swift
//  Common
//
//  Created by Bain Kennedy on 10/9/24.
//
import Foundation

public enum LoyaltyTier: Int, Hashable, Comparable, CaseIterable, Sendable, Codable {
    case member = 1
    case silver = 2
    case gold = 3
    case platinum = 4
    case titanium = 5
    case ambassador = 6
    
    @MainActor
    private struct RewardsLevel: Sendable {
        var levelDictionary: [LoyaltyTier : Int] = [:]
        init() {
            var levelString: String = MobileConfigManager.shared.configuration.rewardsAccountRequiredLevelRevenue
            if levelString.isEmpty  {
                levelString = "0,0,0,0,23000"
            }
            let revenues = levelString
                .split(separator: ",")
                .enumerated()
                .map { entry -> (LoyaltyTier, Int) in
                    let revenue = Int(String(entry.element)) ?? 0

                    return switch entry.offset {
                    case 0: (.silver, revenue)
                    case 1: (.gold, revenue)
                    case 2: (.platinum, revenue)
                    case 3: (.titanium, revenue)
                    case 4: (.ambassador, revenue)
                    default: (.member, 0)
                    }
                }
            levelDictionary = Dictionary(uniqueKeysWithValues: revenues)
        }
        
        func value(for level: LoyaltyTier) -> Int? {
            levelDictionary[level]
        }
    }
    
    public static func loyaltyMilestones(for tier: LoyaltyTier) -> [Int] {
        return LoyaltyTier
            .allCases
            .filter { tier >= $0 }
            .map(\.nightsRequired)
    }
    
    public static func < (lhs: LoyaltyTier, rhs: LoyaltyTier) -> Bool {
        return (lhs.rawValue < rhs.rawValue)
    }
    
    public var localizedName: LocalizedStringResource {
        switch self {
        case .member: .loyaltyTier.tierLevelMember
        case .silver: .loyaltyTier.tierLevelSilver
        case .gold: .loyaltyTier.tierLevelGold
        case .platinum: .loyaltyTier.tierLevelPlatinum
        case .titanium: .loyaltyTier.tierLevelTitanium
        case .ambassador: .loyaltyTier.tierLevelAmbassador
        }
    }
    
    public var name: String {
        switch self {
        case .member: "Member"
        case .silver: "Silver Elite"
        case .gold: "Gold Elite"
        case .platinum: "Platinum Elite"
        case .titanium: "Titanium Elite"
        case .ambassador: "Ambassador Elite"
        }
    }
    
    public var nightsRequired: Int {
        switch self {
        case .member: 0
        case .silver: 10
        case .gold: 25
        case .platinum: 50
        case .titanium: 75
        case .ambassador: 100
        }
    }
    
    public var unlockRequirement: LocalizedStringResource {
        switch self {
        case .ambassador: LocalizedStringResource("Stay at least \(nightsRequired) nights + $23,000", bundle: .atURL(Bundle.module.bundleURL)) // TODO: retrieve value from API
        default: LocalizedStringResource("Stay \(nightsRequired) nights or more to unlock", bundle: .atURL(Bundle.module.bundleURL))
            
        }
    }
    
    public var nextLoyaltyTier: LoyaltyTier {
        return LoyaltyTier(rawValue: rawValue + 1) ?? .ambassador
    }
    
    @MainActor
    public var requiredRevenue: Int? {
        RewardsLevel().value(for: self)
    }
}

public extension LoyaltyTier {
    
    var memberLevel: String {
        switch self {
        case .member: "BASIC"
        case .silver: "SILVER"
        case .gold: "GOLD"
        case .platinum: "PLATINUM"
        case .titanium: "TITANIUM"
        case .ambassador: "AMBASSADOR"
        }
    }
}

extension LocalizedStringResource {
    static nonisolated var loyaltyTier: LoyaltyTierLocalizable { LoyaltyTierLocalizable() }

    internal struct LoyaltyTierLocalizable {
        internal var tierLevelMember: LocalizedStringResource {
            .init(
                "loyalty_tier_level_member",
                defaultValue: "Member",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Member - Title"
            )
        }
        
        internal var tierLevelSilver: LocalizedStringResource {
            .init(
                "loyalty_tier_level_silver",
                defaultValue: "Silver Elite",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Silver - Title"
            )
        }
        
        internal var tierLevelGold: LocalizedStringResource {
            .init(
                "loyalty_tier_level_gold",
                defaultValue: "Gold Elite",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Gold - Title"
            )
        }
        
        internal var tierLevelPlatinum: LocalizedStringResource {
            .init(
                "loyalty_tier_level_platinum",
                defaultValue: "Platinum Elite",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Platinum - Title"
            )
        }
        
        internal var tierLevelTitanium: LocalizedStringResource {
            .init(
                "loyalty_tier_level_titanium",
                defaultValue: "Titanium Elite",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Titanium - Title"
            )
        }
        
        internal var tierLevelAmbassador: LocalizedStringResource {
            .init(
                "loyalty_tier_level_ambassador",
                defaultValue: "Ambassador Elite",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Loyalty - Tier Level Ambassador - Title"
            )
        }
    }
}
