//
//  LoyaltyTierTests.swift
//  Common
//
//  Created by Bain Kennedy on 11/7/24.
//

import Testing
import Foundation
@testable import Common


@Test
func loyaltyTierMilestoneTests() async throws {
    let milestoneNightsAmbassador = LoyaltyTier.loyaltyMilestones(for: .ambassador)
    #expect(milestoneNightsAmbassador == [0, 10, 25, 50, 75, 100])
    
    let milestoneNightsPlatinum = LoyaltyTier.loyaltyMilestones(for: .platinum)
    #expect(milestoneNightsPlatinum == [0, 10, 25, 50])
    
    let milestoneNightsSilver = LoyaltyTier.loyaltyMilestones(for: .silver)
    #expect(milestoneNightsSilver == [0, 10])
}

@Test
func loyaltyTierLevelTests() async throws {
    var tier = LoyaltyTierLevelType(rawValue: "PLR")
    #expect(tier?.loyaltyTier == .platinum)
    
    tier = LoyaltyTierLevelType(rawValue: "PPC")
    #expect(tier?.loyaltyTier == .titanium)
    
    tier = LoyaltyTierLevelType(rawValue: "PFS")
    #expect(tier?.loyaltyTier == .ambassador)
}


//@Test
//func loyaltyTierNameTests() {
//    let ambassadorTier = LoyaltyTier.ambassador
//    
//    #expect(String(localized: ambassadorTier.localizedName) == "Ambassador Elite")
//    
//    let zhLocale = Locale(identifier: "zh")
//    #expect(String(localized: ambassadorTier.localizedName, locale: zhLocale)  == "尊贵大使会员")
//    
//}
