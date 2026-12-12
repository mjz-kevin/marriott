//
//  File.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/8/6.
//

import Foundation

struct PropertyTransportation: Identifiable {
    let id: String
    let name: String
    let code: Code
    let attribute: String?
}

extension PropertyTransportation {
    enum Code: String, CaseIterable {
        case onSiteParking = "On-site parking"
        case offSiteParking = "Off-site parking"
        case valetParking = "Valet parking"
        case parking = "parking"
    }
}

extension [PropertyTransportation] {
    var parkingFee: String {
        map { $0.name }
            .joined(separator: "\n")
    }

    var additionalCharges: String? {
        let additionalChargeCodes: Set<String> = ["HAC.63", "HAC.97", "HAC.68", "HAC.64"]

        let filtered = filter { transportation in
            guard let attribute = transportation.attribute else {
                return false
            }
            let uppercased = attribute.uppercased()
            let matches = additionalChargeCodes.contains(uppercased)
            return matches
        }

        guard !filtered.isEmpty else {
            return nil
        }

        let result = filtered.map { $0.name }.joined(separator: "\n")
        return result
    }
}
