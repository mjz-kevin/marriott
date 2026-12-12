//
//  DigitalKeyVendorType.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation

/// Domain representation of digital key vendor types
public enum DigitalKeyVendorType: String, Hashable, Sendable {
    case kaba
    case onity
    case ving
}

// MARK: - GraphQL Conversions
extension DigitalKeyVendorType {
    /// Converts to GraphQL enum type
    func toUXL() -> TripsUXLGraph.HotelOpsDigitalKeyVendorType {
        switch self {
        case .kaba:
            return .kaba
        case .onity:
            return .onity
        case .ving:
            return .ving
        }
    }
    
    /// Creates from GraphQL enum type
    init(from uxl: TripsUXLGraph.HotelOpsDigitalKeyVendorType) {
        switch uxl {
        case .kaba:
            self = .kaba
        case .onity:
            self = .onity
        case .ving:
            self = .ving
        }
    }
}
