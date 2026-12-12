//
//  LoyaltyTier.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 10/9/24.
//
import SwiftUI
import Common 


extension LoyaltyTier {
   
    var activeBenefitCount: Int {
        LoyaltyBenefits().activeBenefitCount(for: self)
    }
}
