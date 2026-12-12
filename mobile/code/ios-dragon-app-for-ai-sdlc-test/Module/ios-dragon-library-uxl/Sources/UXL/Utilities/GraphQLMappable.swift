//
//  GraphQLMappable.swift
//  UXL
//
//  Created by Paul Kim on 6/14/25.
//

import Common
import ApolloAPI

// MARK: - GraphQLMappable Protocol

/// Protocol for types that can be mapped from GraphQL/Apollo sources
public protocol GraphQLMappable: MapperTarget where Source: SelectionSet { }

// MARK: - GraphQLEnum Support

/// Error type for GraphQL enum mapping operations
public enum GraphQLMappingError: Error {
    /// Thrown when attempting to map an unknown enum value
    case unknownEnumValue(String)
    /// Thrown when attempting to map a lookup with an unsupported code type
    case unsupportedLookupCodeType(String)
}

extension Mapper {
    
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, GraphQLEnum<Value>>) -> Mapper<Value> {
        let propertyName = String(describing: keyPath).components(separatedBy: ".").last ?? String(describing: Value.self)
        return map { source in
            let graphQLEnum = source[keyPath: keyPath]
            guard let value = graphQLEnum.value else {
                throw MapperError.missingValue(path: "\(self.path).\(propertyName)")
            }
            return value
        }
    }

    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, GraphQLEnum<Value>?>) -> Mapper<Value> {
        let propertyName = String(describing: keyPath).components(separatedBy: ".").last ?? String(describing: Value.self)
        return map { source in
            guard let graphQLEnum = source[keyPath: keyPath] else {
                throw MapperError.missingValue(path: "\(self.path).\(propertyName)")
            }
            guard let value = graphQLEnum.value else {
                throw MapperError.missingValue(path: "\(self.path).\(propertyName).value")
            }
            return value
        }
    }
    
}

// MARK: Re-export Mapper types

public typealias Mapper = Common.Mapper
public typealias MapperError = Common.MapperError
public typealias MapperTarget = Common.MapperTarget
