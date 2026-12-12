//
//  GraphQLEnumMappable.swift
//  UXL
//
//  Created by Paul Kim on 6/16/25.
//

import Common

/// Protocol for types that can be initialized from GraphQL enum values
public protocol GraphQLEnumMappable: MapperTarget where Source: EnumType {
    init(from source: Source)
}

extension GraphQLEnumMappable {
    /// Initialize from a GraphQLEnum wrapper, throwing if the value is unknown
    public init(from source: GraphQLEnum<Source>) throws {
        switch source {
        case .case(let value):
            self.init(from: value)
        case .unknown(let rawValue):
            throw GraphQLMappingError.unknownEnumValue(rawValue)
        }
    }
    
    /// Default implementation for MapperTarget conformance
    public init(from mapper: Mapper<Source>) throws {
        let source = try mapper.getValue()
        self.init(from: source)
    }
}

// MARK: - Mapper Extension for Code to Enum Bridging

extension Mapper where Source == String {
    /// Map function for GraphQLEnumMappable types when mapping from String
    public func map<T: GraphQLEnumMappable>(_ type: T.Type) -> Mapper<T> {
        self.map { code in
            // Convert code string to GraphQL enum type
            guard let graphQLEnum = T.Source(rawValue: code) else {
                throw MapperError.missingValue(path: "\(self.path).as\(T.self)")
            }

            // Convert to domain enum using GraphQLEnumMappable
            return T(from: graphQLEnum)
        }
    }
}
