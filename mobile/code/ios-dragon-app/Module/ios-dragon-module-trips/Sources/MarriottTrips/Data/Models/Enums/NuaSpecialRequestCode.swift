//
//  NuaSpecialRequestCodes.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation

/// Domain representation of NUA (Night Use Award) special request codes
public enum NuaSpecialRequestCode: String, Hashable, Sendable {
    /// For MARSHA/DSP
    case n2 = "N2"
    /// For ACRS
    case ur = "UR"
}

// MARK: - GraphQL Conversions
extension NuaSpecialRequestCode {
    /// Converts to GraphQL enum type
    func toUXL() -> TripsUXLGraph.NuaSpecialRequestCode {
        switch self {
        case .n2:
            return .n2
        case .ur:
            return .ur
        }
    }
    
    /// Creates from GraphQL enum type
    init(from uxl: TripsUXLGraph.NuaSpecialRequestCode) {
        switch uxl {
        case .n2:
            self = .n2
        case .ur:
            self = .ur
        }
    }
}
