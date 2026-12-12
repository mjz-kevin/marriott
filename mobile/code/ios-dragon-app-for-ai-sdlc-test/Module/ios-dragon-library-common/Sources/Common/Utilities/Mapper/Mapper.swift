//
//  Mapper.swift
//  Common
//
//  Created by Paul Kim on 6/13/25.
//

import Foundation
import OSLog

/// A wrapper for navigating and transforming nested data structures with automatic error propagation.
///
/// Mapper provides a way to safely access deeply nested properties without the need for guard/if lets using dynamic member lookup to
/// achieve simple dot-notation that handles unwrapping and error propagation under the hood.
///
/// Example:
/// ```
/// let value = try Mapper(from: foo).bar.map(Baz.init).getValue()
/// ```
@dynamicMemberLookup
public struct Mapper<Source> {

    public let result: Result<Source, Error>
    public let path: String

    /// Creates a mapper with a value
    public init(from source: Source) {
        self.result = .success(source)
        self.path = String(describing: Source.self)
    }

    /// Creates a mapper from a Result (usually from another mapper operation)
    public init(result: Result<Source, Error>) {
        self.result = result
        self.path = String(describing: Source.self)
    }

    /// Internal initializer with explicit path
    init(result: Result<Source, Error>, path: String) {
        self.result = result
        self.path = path
    }

}

extension Mapper {
    
    /// Transform the value inside the mapper.
    /// If there's already an error, it just passes the error along.
    public func map<Value>(_ transform: (Source) throws -> Value) -> Mapper<Value> {
        let newResult = result.flatMap { source in
            Result {
                try transform(source)
            }
        }
        return Mapper<Value>(result: newResult, path: path)
    }
    
    /// Map function for sequence outputs - returns MapperSequence instead
    public func map<Element>(_ transform: (Source) throws -> [Element]) -> MapperSequence<Element> {
        switch result {
        case .success(let source):
            do {
                // Apply the transformation to get the array
                let array = try transform(source)
                // Use lazy initialization - defer Mapper creation until terminal operation
                return MapperSequence(raw: array, basePath: path)
            } catch {
                // If transformation fails, create a sequence with the error
                return MapperSequence([Mapper<Element>(result: .failure(error), path: path)])
            }
        case .failure(let error):
            // If source mapper failed, create a sequence with the same error
            return MapperSequence([Mapper<Element>(result: .failure(error), path: path)])
        }
    }

    /// Map function for array of optionals - filters out nils automatically
    public func map<Element>(_ transform: (Source) throws -> [Element?]) -> MapperSequence<Element> {
        switch result {
        case .success(let source):
            do {
                // Apply the transformation to get the array
                let array = try transform(source)
                // Filter nils and use lazy initialization
                let nonNilElements = array.compactMap { $0 }
                return MapperSequence(raw: nonNilElements, basePath: path)
            } catch {
                // If transformation fails, create a sequence with the error
                return MapperSequence([Mapper<Element>(result: .failure(error), path: path)])
            }
        case .failure(let error):
            // If source mapper failed, create a sequence with the same error
            return MapperSequence([Mapper<Element>(result: .failure(error), path: path)])
        }
    }

    public func map<T>(_ transform: (Source) -> T?) -> Mapper<T> {
        let newResult = result.flatMap { source in
            Result<T, Error> {
                guard let value = transform(source) else {
                    throw MapperError.missingValue(path: "\(self.path)")
                }
                return value
            }
        }
        return Mapper<T>(result: newResult, path: path)
    }

}

// MARK: - Non-Array Properties

extension Mapper {

    /// Access a property using dot notation (e.g., mapper.name)
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, Value>) -> Mapper<Value> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        let newResult = result.map { source in
            source[keyPath: keyPath]
        }

        return Mapper<Value>(result: newResult, path: newPath)
    }

    /// Access an optional property - automatically unwraps it or throws missingValue
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, Value?>) -> Mapper<Value> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        let newResult = result.flatMap { source in
            Result<Value, Error> {
                guard let value = source[keyPath: keyPath] else {
                    throw MapperError.missingValue(path: newPath)
                }
                return value
            }
        }

        return Mapper<Value>(result: newResult, path: newPath)
    }
    
}

extension Mapper {
    
    /// Validates the value using a custom rule. If validation fails, returns a mapper with validationFailed error.
    public func validate(_ validationRule: (Source) -> Bool) -> Self {
        switch result {
        case .success(let source):
            guard validationRule(source) else {
                return Mapper(result: .failure(MapperError.validationFailed(path: path)), path: path)
            }
            return self
        case .failure:
            return self // persist failure
        }
    }
}

// MARK: - Array Properties

extension Mapper {
    
    /// Access an array property (e.g., mapper.items returns MapperSequence)
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element]>) -> MapperSequence<Element> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        switch result {
        case .success(let source):
            let array = source[keyPath: keyPath]
            // Use lazy initialization - defer Mapper creation until terminal operation
            return MapperSequence(raw: array, basePath: newPath)
        case .failure(let error):
            return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
        }
    }

    /// Access an optional array - unwraps or throws missingValue
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element]?>) -> MapperSequence<Element> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        switch result {
        case .success(let source):
            guard let array = source[keyPath: keyPath] else {
                let error = MapperError.missingValue(path: newPath)
                return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
            }
            // Use lazy initialization - defer Mapper creation until terminal operation
            return MapperSequence(raw: array, basePath: newPath)
        case .failure(let error):
            return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
        }
    }

    /// Access array of optionals
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element?]>) -> MapperSequence<Element> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        switch result {
        case .success(let source):
            let array = source[keyPath: keyPath]
            // Filter out nils and use lazy initialization
            let nonNilElements = array.compactMap { $0 }
            return MapperSequence(raw: nonNilElements, basePath: newPath)
        case .failure(let error):
            return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
        }
    }

    /// Access optional array of optionals
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element?]?>) -> MapperSequence<Element> {
        let propertyName = MapperUtility.extractPropertyName(from: keyPath)
        let newPath = "\(path).\(propertyName)"

        switch result {
        case .success(let source):
            guard let optionalArray = source[keyPath: keyPath] else {
                let error = MapperError.missingValue(path: newPath)
                return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
            }
            // Filter out nils and use lazy initialization
            let nonNilElements = optionalArray.compactMap { $0 }
            return MapperSequence(raw: nonNilElements, basePath: newPath)
        case .failure(let error):
            return MapperSequence([Mapper<Element>(result: .failure(error), path: newPath)])
        }
    }
    
}

// MARK: - Terminal Operations

extension Mapper {
    /// Get the value or throw an error
    public func getValue() throws -> Source {
        try result.get()
    }
    
    /// Get the value as an optional (nil if there's an error)
    public func getOptionalValue() -> Source? {
        try? result.get()
    }
    
    /// Get the value or use a default
    public func getValue(or fallback: Source) -> Source {
        getOptionalValue() ?? fallback
    }
    
}

// MARK: - Errors

public enum MapperError: Error, CustomStringConvertible {
    case missingValue(path: String)
    case validationFailed(path: String)

    public var description: String {
        switch self {
        case .missingValue(let path):
            return "Missing value at path: \(path)"
        case .validationFailed(let path):
            return "Validation failed at path: \(path)"
        }
    }
}

// MARK: - Property Name Extraction

enum MapperUtility {
    
    /// Extracts the property name from a KeyPath for path tracking
    static func extractPropertyName<T, V>(from keyPath: KeyPath<T, V>) -> String {
        let description = String(describing: keyPath)

        // Handle format: \Type.property
        if description.hasPrefix("\\") {
            let components = description.components(separatedBy: ".")
            if let lastComponent = components.last {
                if let angleIndex = lastComponent.firstIndex(of: "<") {
                    return String(lastComponent[..<angleIndex])
                }
                return lastComponent
            }
        }

        // Handle other formats by looking for last dot
        if let lastDot = description.lastIndex(of: ".") {
            let start = description.index(after: lastDot)
            let propertyName = String(description[start...])
            if let angleIndex = propertyName.firstIndex(of: "<") {
                return String(propertyName[..<angleIndex])
            }
            return propertyName
        }

        // Fallback to cleaned description
        return description
    }
}

private let mapperLogger = Logger(subsystem: Bundle.main.bundleIdentifier ?? "Common", category: "Mapper")
