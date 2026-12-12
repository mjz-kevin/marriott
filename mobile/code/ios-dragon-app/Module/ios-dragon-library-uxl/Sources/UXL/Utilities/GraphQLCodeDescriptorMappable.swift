//
//  GraphQLCodeDescriptorMappable.swift
//  UXL
//
//  Created by Paul Kim on 6/16/25.
//

import Common

/// Protocol for domain types that can be mapped from GraphQL code/description structures
public protocol GraphQLCodeDescriptorMappable: GraphQLMappable {
    associatedtype Code
    var code: Code { get }
    var description: String? { get }
    
    init(code: Code, description: String?)
}

/// Protocol for GraphQL types that have code and description properties
public protocol GraphQLCodeDescriptor {
    var code: String? { get }
    var description: String? { get }
}

extension GraphQLCodeDescriptorMappable where Code: GraphQLEnumMappable, Source: GraphQLCodeDescriptor {
    /// Default implementation for mapping code/description objects with enum codes
    public init(from mapper: Mapper<Source>) throws {
        self.init(
            code: try mapper.code.map(Code.self).getValue(),
            description: mapper.description.getOptionalValue()
        )
    }
}

extension GraphQLCodeDescriptorMappable where Code == String, Source: GraphQLCodeDescriptor {
    /// Default implementation for mapping code/description objects with String codes
    public init(from mapper: Mapper<Source>) throws {
        self.init(
            code: try mapper.code.getValue(),
            description: mapper.description.getOptionalValue()
        )
    }
}
