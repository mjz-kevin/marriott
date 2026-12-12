//
//  LoyaltyTier+Additional.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/16.
//

import Common

extension LoyaltyTier {
    var isPremiumTier: Bool {
        self > .platinum
    }
}
