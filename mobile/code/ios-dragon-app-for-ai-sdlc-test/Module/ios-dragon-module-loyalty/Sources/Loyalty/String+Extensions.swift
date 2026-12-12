//
//  Extensions.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 7/28/25.
//

import Foundation

extension String {
    var localizedStringResource: LocalizedStringResource {
        LocalizedStringResource(stringLiteral: self)
    }
    func nilIfEmpty() -> String? {
        isEmpty ? nil : self
    }
    
    func nilIfBlank() -> String? {
        trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? nil : self
    }
    
    var formattedChinesePhoneNumber: String {
        if isBlank() {
            return self
        }
        return components(separatedBy: " ").joined()
    }
}

extension LocalizedStringResource {
    var localizedString: String {
        String(localized: self)
    }
}
