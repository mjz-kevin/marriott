//
//  WanStyleRateFormatStyle.swift
//  MarriottSearch
//

import Foundation

/// Formats search result cash/points rates.
/// Values below 100,000 use grouped decimal notation; larger values use floor-divided 万 units.
struct WanStyleRateFormatStyle: FormatStyle {
    typealias FormatInput = Int
    typealias FormatOutput = String
    
    static let wanAbbreviationMinimumValue = 100_000
    
    func format(_ value: Int) -> String {
        if value >= Self.wanAbbreviationMinimumValue {
            return "\(value / 10_000)万"
        }
        return value.formatted(.number)
    }
}

extension FormatStyle where Self == WanStyleRateFormatStyle {
    static var wanStyleRate: WanStyleRateFormatStyle { .init() }
}
