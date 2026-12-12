//
//  BrandTier+Analytics.swift
//  CommonData
//
//  Created by Ethan on 2026/4/8.
//

import Common

public extension BrandTier {
    
    var trackingValue: String {
        switch self {
        case .luxury: "Lux"
        case .premium: "Prem"
        case .select: "Sele"
        case .longerStays: "Lonst"
        case .midScale: "Midscale"
        }
    }
}
