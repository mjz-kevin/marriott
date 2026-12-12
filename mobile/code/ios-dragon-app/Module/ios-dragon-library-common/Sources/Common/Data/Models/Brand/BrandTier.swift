//
//  BrandTier.swift
//  Common
//
//  Created by Nobel on 2025/9/17.
//

import Foundation

public enum BrandTier: String, Sendable, CaseIterable {
    case luxury = "Luxury"
    case premium = "Premium"
    case select = "Select"
    case midScale = "Midscale"
    case longerStays = "Longer Stays"

    public var localizedName: LocalizedStringResource {
        switch self {
        case .luxury:
            .brandTierLuxury
        case .premium:
            .brandTierPremium
        case .select:
            .brandTierSelect
        case .longerStays:
            .brandTierLongerStays
        case .midScale:
            .brandTierMidScale
        }
    }
}
