//
//  File.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/24.
//

import Foundation

extension Room {
    struct Terms: Hashable {
        var roomId: String
        var isMustAccept: Bool
        var isVerificationRequired: Bool
        var productRules: [Rule]
        var reward: Reward?
        var freeCancellationDate: Date?
        
        struct Rule: Hashable, Identifiable {
            var id: String {
                code.rawValue
            }
            var code: Code
            var title: String
            var descriptions: [String]
            var isRefundable: Bool
            var isMustAccept: Bool
            var dateTime: Date?
        }
    }
}

extension Room {
    struct Reward: Hashable {
        var isApplied: Bool
        var description: [String]
    }
}

extension Room.Terms.Rule {
    enum Code: String, Hashable {
        /// For non-DTT
        case CF
        case CP
        case DE
        case RF
        case VZ
        /// For DTT only
        case CPC
        /// Gurantee Policy
        case GP
        
        /// Extra codes
        case AD
        case AR
        case DI
    }
}

extension Room.Terms {
    var cancellationPolicyTailDescription: String? {
        let cancellationPolicyRuleCodes: [Room.Terms.Rule.Code] = [.CP, .CF, .CPC]
        let filteredRules = productRules.filter { cancellationPolicyRuleCodes.contains($0.code) }
        var cancellationPolicyMap: [Room.Terms.Rule.Code: String] = [:]
        for rule in filteredRules {
            cancellationPolicyMap[rule.code] = rule.descriptions.joined(separator: " ")
        }

        // - adopt CPC if it presents, and ignore CP/CF
        // - adopt concatenation of CP+CF if missing CPC, and result could be among:
        //    - CP+CF if both presents
        //    - CP if missing CF
        //    - CF if missing CP
        let description: String
        if let cpcPolicy = cancellationPolicyMap[.CPC] {
            description = cpcPolicy
        } else {
            description = [
                cancellationPolicyMap[.CP],
                cancellationPolicyMap[.CF]
            ]
                .compactMap { $0 }
                .joined(separator: " ")
        }
        
        return description.isEmpty ? nil : description
    }
}
