//
//  RateTypeData.swift
//  CommonData
//
//  Created by Bain Kennedy on 8/18/25.
//

import Foundation

/// Lightweight data structure for rate type information
/// Used for cross-module data sharing
public struct RateTypeData: Codable, Equatable, Hashable, Sendable {
    public enum Category: String, Codable, CaseIterable, Sendable {
        case regularRate
        case points
        case aaa
        case governmentMilitary
        case seniorDiscount
        case userInput
    }
    
    public var category: Category
    public var code: String
    public var isSelected: Bool
    public var rateDescription: String?
    
    public init(category: Category, code: String = "", isSelected: Bool = false, rateDescription: String? = nil) {
        self.category = category
        self.code = code
        self.isSelected = isSelected
        self.rateDescription = rateDescription
    }
    
    public var id: String {
        "\(category.rawValue)-\(code)"
    }
    
    /// Default regular rate
    public static var regularRate: RateTypeData {
        RateTypeData(category: .regularRate, code: "")
    }
    
    public var isSpecialRate: Bool {
        switch self.category {
        case .regularRate, .points: return false
        default: return true
        }
    }
}
