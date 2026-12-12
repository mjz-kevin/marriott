//
//  MapperTarget.swift
//  Common
//
//  Created by Paul Kim on 6/14/25.
//

import Foundation

/// Protocol for types that can be initialized from a Mapper.
/// 
/// Conform to this protocol when you want to convert from one data representation to another
/// using a Mapper.
public protocol MapperTarget {
    associatedtype Source
    init(from mapper: Mapper<Source>) throws
}

public extension MapperTarget {
    /// Default implementation that wraps the source value in a Mapper and invokes the init required by MapperTarget.
    init(from source: Source) throws {
        try self.init(from: Mapper(from: source))
    }
}
