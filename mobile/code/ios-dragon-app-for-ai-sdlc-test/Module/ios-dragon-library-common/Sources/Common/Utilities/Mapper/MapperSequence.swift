//
//  MapperSequence.swift
//  Common
//
//  Created by Paul Kim on 6/14/25.
//

import Foundation

/// Helper for mapping arrays/sequences
///
/// MapperSequence enables chaining through nested arrays using the same dot notation as Mapper.
/// When you access an array property on a Mapper, it returns a MapperSequence that lets you
/// continue accessing properties on all elements at once.
///
/// ## Example - Nested Collections
/// ```swift
/// struct Family {
///     let children: [Person]
/// }
/// struct Person {
///     let name: String
///     let children: [Person]?  // grandchildren
/// }
///
/// let mapper = Mapper(from: family)
/// 
/// // Get all children's names
/// let childNames = mapper.children.name.getValues()
///
/// // Get all grandchildren's names - MapperSequence flattens nested arrays
/// let grandchildNames = mapper.children.children.name.getValues()
///
/// // Get specific grandchild
/// let frank = try mapper.children.children.first(where: { $0.name == "Frank" }).getValue()
/// ```
@dynamicMemberLookup
public struct MapperSequence<Source> {
    private enum Storage {
        /// Lazy - no Mappers created yet
        case raw([Source], basePath: String)
        /// Eager - Mappers already exist
        case mappers([Mapper<Source>])
    }

    private let storage: Storage

    /// Creates a sequence from an array of mappers
    public init(_ mappers: [Mapper<Source>]) {
        self.storage = .mappers(mappers)
    }

    /// Internal initializer for lazy construction from raw values
    init(raw: [Source], basePath: String) {
        self.storage = .raw(raw, basePath: basePath)
    }

    /// Materializes mappers when needed
    private var mappers: [Mapper<Source>] {
        switch storage {
        case .raw(let sources, let basePath):
            return sources.enumerated().map { index, source in
                Mapper(result: .success(source), path: "\(basePath)[\(index)]")
            }
        case .mappers(let mappers):
            return mappers
        }
    }
    
    /// Access a property on each element (e.g., mapperSequence.name)
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, Value>) -> MapperSequence<Value> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.map { $0[keyPath: keyPath] }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<Value>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<Value>(mappers.map { $0[dynamicMember: keyPath] })
        }
    }
    
    /// Access an optional property on each element
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source, Value?>) -> MapperSequence<Value> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.compactMap { $0[keyPath: keyPath] }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<Value>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<Value>(mappers.map { $0[dynamicMember: keyPath] })
        }
    }

    /// Access an array property on each element
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element]>) -> MapperSequence<[Element]> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.map { $0[keyPath: keyPath] }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<[Element]>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<[Element]>(mappers.map { mapper in
                mapper.map { source in
                    source[keyPath: keyPath]
                }
            })
        }
    }

    /// Access an optional array property on each element, unwrapping nil
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element]?>) -> MapperSequence<[Element]> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.map { $0[keyPath: keyPath] ?? [] }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<[Element]>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<[Element]>(mappers.map { mapper in
                mapper.map { source in
                    source[keyPath: keyPath] ?? []
                }
            })
        }
    }

    /// Access an array of optionals property on each element, filtering out nils
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element?]>) -> MapperSequence<[Element]> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.map { $0[keyPath: keyPath].compactMap { $0 } }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<[Element]>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<[Element]>(mappers.map { mapper in
                mapper.map { source in
                    source[keyPath: keyPath].compactMap { $0 }
                }
            })
        }
    }

    /// Access an optional array of optionals property on each element, unwrapping and filtering nils
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source, [Element?]?>) -> MapperSequence<[Element]> {
        switch storage {
        case .raw(let sources, let basePath):
            let values = sources.map { $0[keyPath: keyPath]?.compactMap { $0 } ?? [] }
            let propertyName = MapperUtility.extractPropertyName(from: keyPath)
            return MapperSequence<[Element]>(raw: values, basePath: "\(basePath).\(propertyName)")
        case .mappers(let mappers):
            return MapperSequence<[Element]>(mappers.map { mapper in
                mapper.map { source in
                    source[keyPath: keyPath]?.compactMap { $0 } ?? []
                }
            })
        }
    }

    // MARK: - Terminal Operations

    /// Get all successful values from the sequence, ignoring any errors
    public func getValues() -> [Source] {
        switch storage {
        case .raw(let sources, _):
            return sources
        case .mappers(let mappers):
            return mappers.compactMap { $0.getOptionalValue() }
        }
    }

    /// Get raw Result objects for all mappers in the sequence
    public func getResults() -> [Result<Source, Error>] {
        switch storage {
        case .raw(let sources, _):
            return sources.map { .success($0) }
        case .mappers(let mappers):
            return mappers.map { $0.result }
        }
    }

    // TODO: need to implement error collection
//    public func getValues(using strategy: SequenceMappingStrategy = .ignoreFailures) {
//
//    }
    
}

/// Error handling strategies for sequence operations
public enum SequenceMappingStrategy {
    /// Fail immediately on the first error
    case failFast
    /// Process all, then report every error
    case accumulateErrors
    /// Never throw—just return all successes
    case ignoreFailures
}

public struct MappingErrorGroup: Error {
    public var errors: [Error]
}

extension MapperSequence {
    
    /// Find the first element matching a condition
    public func first(where predicate: (Source) -> Bool) -> Mapper<Source> {
        let match = mappers
            .first { mapper in
                guard let value = mapper.getOptionalValue() else {
                    return false
                }
                return predicate(value)
            }

        guard let match else {
            // Get path from first mapper if available, otherwise use generic path
            let path = mappers.first?.path ?? "MapperSequence<\(Source.self)>"
            return Mapper(result: .failure(MapperError.missingValue(path: "\(path).first(where:)")), path: path)
        }
         return match
    }

    /// Get the first element (or error if empty)
    public func first() -> Mapper<Source> {
        guard let firstMapper = mappers.lazy.first else {
            let path = "MapperSequence<\(Source.self)>.first()"
            return Mapper(result: .failure(MapperError.missingValue(path: path)), path: path)
        }
        return firstMapper
    }
    
    /// Keep only elements that match the condition
    public func filter(_ isIncluded: (Source) -> Bool) -> MapperSequence<Source> {
        let filtered = mappers
            .filter { mapper in
                do {
                    return isIncluded(try mapper.getValue())
                } catch {
                    return false
                }
            }
        
        return MapperSequence(filtered)
    }
    
    public func sorted(by areInIncreasingOrder: (Source, Source) -> Bool) -> MapperSequence<Source> {
        let sorted = mappers.sorted { lhs, rhs in
            switch (lhs.result, rhs.result) {
            case (.success(let lhsValue), .success(let rhsValue)):
                return areInIncreasingOrder(lhsValue, rhsValue)
            case (.success, .failure):
                return true
            default:
                return false
            }
        }
        return MapperSequence(sorted)
    }
    
    public func sorted<C: Comparable>(by keyPath: KeyPath<Source, C>, _ comparator: (C, C) -> Bool) -> MapperSequence<Source> {
        sorted { element1, element2 in
            comparator(element1[keyPath: keyPath], element2[keyPath: keyPath])
        }
    }
    
    /// Returns a mapper sequence with the elements sorted by comparing a property at the given keyPath using default ordering.
    public func sorted<C: Comparable>(by keyPath: KeyPath<Source, C>) -> MapperSequence<Source> {
        sorted(by: keyPath, <)
    }

    /// Returns a mapper containing the result of combining the elements of the sequence using the given closure.
    public func reduce<Value>(_ initialResult: Value, _ nextPartialResult: (Value, Source) -> Value) -> Mapper<Value> {
        let result = mappers.reduce(initialResult) { result, mapper in
            guard let value = mapper.getOptionalValue() else { return result }
            return nextPartialResult(result, value)
        }
        return Mapper(from: result)
    }

    public func reduce<Value>(into initialResult: Value, _ updateAccumulatingResult: (inout Value, Source) throws -> Void) rethrows -> Mapper<Value> {
        let result = try mappers.reduce(into: initialResult) { result, mapper in
            guard let value = mapper.getOptionalValue() else { return }
            try updateAccumulatingResult(&result, value)
        }
        return Mapper(from: result)
    }
}


extension MapperSequence {

//    /// Transform each element using a function that takes a Mapper
//    /// Useful when you need the Mapper's error handling inside the transform
//    public func map<U>(_ transform: (Mapper<Source>) throws -> U) -> MapperSequence<U> {
//        MapperSequence<U>(mappers.map { mapper in
//            Mapper<U>(result: mapper.result.flatMap { value in
//                Result {
//                    try transform(Mapper<Source>(from: value))
//                }
//            })
//        })
//    }

    /// Transform each element in the sequence
    public func map<U>(_ transform: (Source) throws -> U) -> MapperSequence<U> {
        MapperSequence<U>(mappers.map { mapper in
            mapper.map(transform)
        })
    }

    /// Transform each element and filter out nils in a single operation
    public func compactMap<U>(_ transform: (Source) throws -> U?) -> MapperSequence<U> {
        let transformedMappers = mappers.compactMap { mapper -> Mapper<U>? in
            switch mapper.result {
            case .success(let source):
                do {
                    guard let transformed = try transform(source) else {
                        return nil
                    }
                    return Mapper<U>(result: .success(transformed), path: mapper.path)
                } catch {
                    return Mapper<U>(result: .failure(error), path: mapper.path)
                }
            case .failure(let error):
                return Mapper<U>(result: .failure(error), path: mapper.path)
            }
        }
        return MapperSequence<U>(transformedMappers)
    }
}

// MARK: - Collection Element Access

extension MapperSequence where Source: Collection {

    /// Access a non-optional property on each element within the collection
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source.Element, Value>) -> MapperSequence<[Value]> {
        MapperSequence<[Value]>(mappers.map { mapper in
            mapper.map { collection in
                collection.map { $0[keyPath: keyPath] }
            }
        })
    }

    /// Access an optional property on each element, unwrapping nils
    public subscript<Value>(dynamicMember keyPath: KeyPath<Source.Element, Value?>) -> MapperSequence<[Value]> {
        MapperSequence<[Value]>(mappers.map { mapper in
            mapper.map { collection in
                collection.compactMap { $0[keyPath: keyPath] }
            }
        })
    }

    /// Access an array property on each element
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source.Element, [Element]>) -> MapperSequence<[[Element]]> {
        MapperSequence<[[Element]]>(mappers.map { mapper in
            mapper.map { collection in
                collection.map { $0[keyPath: keyPath] }
            }
        })
    }

    /// Access an optional array property on each element, unwrapping nils
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source.Element, [Element]?>) -> MapperSequence<[[Element]]> {
        MapperSequence<[[Element]]>(mappers.map { mapper in
            mapper.map { collection in
                collection.compactMap { $0[keyPath: keyPath] }
            }
        })
    }

    /// Access an array of optionals property on each element
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source.Element, [Element?]>) -> MapperSequence<[[Element]]> {
        MapperSequence<[[Element]]>(mappers.map { mapper in
            mapper.map { collection in
                collection.map { $0[keyPath: keyPath].compactMap { $0 } }
            }
        })
    }

    /// Access an optional array of optionals property on each element
    public subscript<Element>(dynamicMember keyPath: KeyPath<Source.Element, [Element?]?>) -> MapperSequence<[[Element]]> {
        MapperSequence<[[Element]]>(mappers.map { mapper in
            mapper.map { collection in
                collection.compactMap { $0[keyPath: keyPath]?.compactMap { $0 } }
            }
        })
    }

    /// Flatten one level of nesting
    public var flattened: MapperSequence<Source.Element> {
        let flattenedMappers = mappers.flatMap { mapper -> [Mapper<Source.Element>] in
            switch mapper.result {
            case .success(let collection):
                return collection.enumerated().map { index, element in
                    Mapper<Source.Element>(result: .success(element), path: "\(mapper.path)[\(index)]")
                }
            case .failure(let error):
                return [Mapper<Source.Element>(result: .failure(error), path: mapper.path)]
            }
        }
        return MapperSequence<Source.Element>(flattenedMappers)
    }
}
