//
//  GraphQLLookupMappable.swift
//  UXL
//
//  Created by Paul Kim on 6/16/25.
//

import Common
import ApolloAPI

/// Protocol for domain types that can be mapped from GraphQL lookup patterns
public protocol GraphQLLookupMappable: GraphQLMappable {
    associatedtype Code
    var code: Code { get }
    var description: String? { get }
    var label: String? { get }
    var enumCode: String? { get }
    
    init(code: Code, description: String?, label: String?, enumCode: String?)
}

/// Protocol for GraphQL types that have lookup properties
public protocol GraphQLLookup {
    var code: String { get }
    var description: String? { get }
    var label: String? { get }
    var enumCode: String? { get }
}

// MARK: - Default Implementations for GraphQLMappable conformers

extension GraphQLLookupMappable where Code == String, Source: GraphQLLookup {
    /// Default implementation for String code types
    public init(from mapper: Mapper<Source>) throws {
        self.init(
            code: try mapper.code.getValue(),
            description: mapper.description.getOptionalValue(),
            label: mapper.label.getOptionalValue(),
            enumCode: mapper.enumCode.getOptionalValue()
        )
    }
}

extension GraphQLLookupMappable where Code: GraphQLEnumMappable, Source: GraphQLLookup {
    /// Default implementation for enum code types
    public init(from mapper: Mapper<Source>) throws {
        self.init(
            code: try mapper.code.map(Code.self).getValue(),
            description: mapper.description.getOptionalValue(),
            label: mapper.label.getOptionalValue(),
            enumCode: mapper.enumCode.getOptionalValue()
        )
    }
}

// MARK: - Default Fallback Implementation

extension GraphQLLookupMappable where Source: GraphQLLookup {
    /// Default fallback implementation for unsupported Code types
    public init(from mapper: Mapper<Source>) throws {
        throw GraphQLMappingError.unsupportedLookupCodeType("\(Code.self)")
    }
}

