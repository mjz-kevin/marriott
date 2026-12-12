//
//  TermsAndConditions.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation
import Common

struct TermsAndConditions: Equatable {
    var mustAcceptTermsAndConditions: Bool = false
    var verificationRequired: Bool = false
    var cancellationFee: MonetaryAmount?
    var freeCancellationUntil: Date?
    var rules: [Rule] = [] {
        didSet {
            updatePolicyText()
        }
    }
    var policyText: String? = nil
    
    mutating func updatePolicyText() {
        let cancellationRules = rules.filter { rule in
            let code = rule.category.code
            return code == .cancellationPolicy ||
                   code == .cancellationFee ||
                   code == .cancellationPolicyCompact
        }

        // Group by tier and format
        var policies: [String] = []

        // Process tiers in order 2, 1, 0 (like global app)
        for tier in 0...2 {
            let tierRules = cancellationRules.reversed().filter { $0.policyTier == tier }
            if !tierRules.isEmpty {
                let descriptions = tierRules.flatMap { $0.descriptions }
                policies.append(descriptions.joined(separator: " "))
            }
        }

        // Also include rules without a tier (legacy format)
        let untierRules = cancellationRules.filter { $0.policyTier == nil }.reversed()
        if !untierRules.isEmpty {
            let descriptions = untierRules.flatMap { $0.descriptions }
            policies.append(descriptions.joined(separator: " "))
        }
        policyText = policies.isEmpty ? nil : policies.joined(separator: "\n\n")
    }

    struct Rule: Identifiable, Equatable, Hashable {
        var id: Self { self }
        var title: String?
        var category: Lookup<RuleCategory>
        var descriptions: [String] = []
        var nonRefundable: Bool = false
        var isModifiable: Bool = false
        var deadline: Date?
        var policyTier: Int?
    }

    /// Rule category codes matching the global app's rule category codes
    enum RuleCategory: String {
        case rateFact = "RF"
        case cancellationPolicy = "CP"
        case cancellationFee = "CF"
        case cancellationPolicyCompact = "CPC"
        case advancePurchase = "AP"
        case advanceDeposit = "AD"
        case venezuela = "VZ"
        case german = "DE"
        case showID = "ID"
        case pointsAdvance = "MRT_PA"
        case guaranteePolicy = "GP"
        case qualifiedRate = "QR"
    }
}
