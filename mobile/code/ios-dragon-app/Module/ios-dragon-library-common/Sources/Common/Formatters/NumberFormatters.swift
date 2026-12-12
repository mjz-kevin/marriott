//
//  NumberFormatters.swift
//  Common
//
//  Created by Bain Kennedy on 12/4/24.
//

import Foundation

public enum BonvoyNumberFormatterType {
    case plain
    
    var formatter: NumberFormatter {
        switch self {
        case .plain:
            return .plainFormat
        }
    }
}

extension NumberFormatter {
    static let plainFormat: NumberFormatter = {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal

        return formatter
    }()
}


public extension Int {
    func string(format: BonvoyNumberFormatterType = .plain) -> String {
        let formatter = format.formatter
        
        return formatter.string(for: self) ?? "0"
    }
}

public extension Double {
    func string(format: BonvoyNumberFormatterType = .plain) -> String {
        let formatter = format.formatter
        
        return formatter.string(for: self) ?? "0"
    }
}
