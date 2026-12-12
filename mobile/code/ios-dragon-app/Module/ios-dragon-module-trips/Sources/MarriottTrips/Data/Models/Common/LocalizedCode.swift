//
//  LocalizedCode.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/28/25.
//

/// A generic container for GraphQL Lookup values that combines a typed code with localized text
public struct Lookup<Code: Hashable & Sendable>: Hashable, Sendable {
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(code)
    }
    
    /// The strongly-typed code value
    public let code: Code
    
    /// The localized description from GraphQL (fallback)
    public let description: String?
    
    /// Initialize from a GraphQL Lookup fragment for RawRepresentable types
    public init(from lookup: TripsUXLGraph.IOSChinaTripsLookupFragment) throws where Code: RawRepresentable, Code.RawValue == String {
        guard let code = Code(rawValue: lookup.code) else {
            throw ParseError.invalidEnumValue(lookup.code, type: String(describing: Code.self))
        }
        self.code = code
        self.description = lookup.description
    }

    /// Initialize from a GraphQL Lookup fragment for String type
    public init(from lookup: TripsUXLGraph.IOSChinaTripsLookupFragment) where Code == String {
        self.code = lookup.code
        self.description = lookup.description
    }
    
    // NOTE: Deprecated - Lookup object type is not used; use IOSChinaLookupFragment instead
//    // TODO: - Remove Lookup in favor of LookupFragment
//    /// Initialize from a GraphQL Lookup fragment for RawRepresentable types
//    public init(from lookup: TripsUXLGraph.Lookup) throws where Code: RawRepresentable, Code.RawValue == String {
//        guard let code = Code(rawValue: lookup.code) else {
//            throw ParseError.invalidEnumValue(lookup.code, type: String(describing: Code.self))
//        }
//        self.code = code
//        self.description = lookup.description
//    }
//
//    // TODO: - Remove Lookup in favor of LookupFragment
//    /// Initialize from a GraphQL Lookup fragment for String type
//    public init(from lookup: TripsUXLGraph.Lookup) where Code == String {
//        self.code = lookup.code
//        self.description = lookup.description
//    }
    
    /// Initialize from just a code string for RawRepresentable types
    public init(from code: String) throws where Code: RawRepresentable, Code.RawValue == String {
        guard let code = Code(rawValue: code) else {
            throw ParseError.invalidEnumValue(code, type: String(describing: Code.self))
        }
        self.code = code
        self.description = nil
    }
    
    /// Initialize from just a code string for String type
    public init(from code: String) where Code == String {
        self.code = code
        self.description = nil
    }
    
    /// Initialize with explicit values (useful for testing)
    public init(code: Code, description: String? = nil) {
        self.code = code
        self.description = description
    }
}

//extension LocalizedCode: Identifiable where Code: RawRepresentable, Code.RawValue == String {
//    public var id: String {
//        return code.rawValue
//    }
//}
//
//extension LocalizedCode: Identifiable where Code == String {
//      public var id: String {
//          return code
//      }
//  }

extension Lookup: Equatable {
    public static func == (lhs: Lookup<Code>, rhs: Lookup<Code>) -> Bool {
        return lhs.code == rhs.code
    }
}

extension Lookup: Codable where Code: Codable {
    enum CodingKeys: String, CodingKey {
        case code
        case description
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        code = try container.decode(Code.self, forKey: .code)
        description = try container.decodeIfPresent(String.self, forKey: .description)
    }

    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(code, forKey: .code)
        try container.encodeIfPresent(description, forKey: .description)
    }
}


