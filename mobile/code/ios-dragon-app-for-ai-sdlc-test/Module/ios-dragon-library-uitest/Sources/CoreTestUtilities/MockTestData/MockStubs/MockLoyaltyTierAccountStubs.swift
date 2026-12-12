//
//  MockLoyaltyTierAccountStubs.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/2/25.
//

extension RewardsScenario {
    public static func silverAccount() -> RewardsScenario {
        return RewardsScenario(
            tierLevel: .silver,
            nextTierLevel: .gold,
            tierLevelType: .silverMember,
            nextTierLevelType: .goldMember
        )
    }
    
    public static func goldAccount() -> RewardsScenario {
        return RewardsScenario(
            tierLevel: .gold,
            nextTierLevel: .platinum,
            tierLevelType: .goldMember,
            nextTierLevelType: .platinumMember
        )
    }

    public static func platinumAccount() -> RewardsScenario {
        return RewardsScenario(
            tierLevel: .platinum,
            nextTierLevel: .platinum,
            tierLevelType: .platinumMember,
            nextTierLevelType: .ambassadorMember
        )
    }
    
    public static func titaniumAccount() -> RewardsScenario {
        return RewardsScenario(
            tierLevel: .platinum,
            nextTierLevel: .platinum,
            tierLevelType: .titaniumMember,
            nextTierLevelType: .ambassadorMember
        )
    }
    
    public static func ambassadorAccount() -> RewardsScenario {
        return RewardsScenario(
            currentPointBalance: 288695,
            tierLevel: .platinum,
            nextTierLevel: .platinum,
            tierLevelType: .ambassadorMember,
            nextTierLevelType: .ambassadorMember,
            totalRevenue: 2579
        )
    }
    
    public static func lifetimeTitanium() -> RewardsScenario {
        return RewardsScenario(
            achieveLevelReasonCode: "AC",
            currentPointBalance: 222800,
            eliteLifetimeNights: 750,
            tierLevel: .platinum,
            nextTierLevel: .platinum,
            tierLevelType: .titaniumMember,
            nextTierLevelType: .ambassadorMember,
            eliteLifetimeLevel: .platinumLifetimeMember,
            totalRevenue: 424
        )
    }
}
