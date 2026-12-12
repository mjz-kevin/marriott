//
//  Sequence+Utils.swift
//  Common
//
//  Created by Paul Kim on 10/23/25.
//

import Foundation

// MARK: Filtering

public extension Sequence {

    /// Returns an array containing the elements of this sequence with elements from another sequence
    /// removed while maintaining the original order.
    ///
    /// - Parameter other: A sequence whose elements should be excluded.
    /// - Returns: An array with elements from `other` removed.
    func removing<S: Sequence>(contentsOf other: S) -> [Iterator.Element] where Iterator.Element: Hashable, S.Element == Iterator.Element {
        let excluded = Set(other)
        return filter { !excluded.contains($0) }
    }

    /// Returns an array containing the elements of this sequence with all occurrences of the specified element
    /// removed while maintaining the original order.
    ///
    /// - Parameter element: The element to exclude from the result.
    /// - Returns: An array with all occurrences of `element` removed.
    func removing(_ element: Iterator.Element) -> [Iterator.Element] where Iterator.Element: Hashable {
        filter { $0 != element }
    }

}

// MARK: Uniquing

public extension Sequence where Element: Hashable {
    /// Returns an array with only the unique elements of this sequence while maintaining the original order.
    ///
    /// - Returns: An array with only the unique elements of this sequence.
    func uniqued() -> [Element] {
        var seen: Set<Element> = []
        var result: [Element] = []
        for element in self {
            if seen.insert(element).inserted {
                result.append(element)
            }
        }
        return result
    }
}

public extension Sequence {
    /// Returns an array with the unique elements of this sequence as determined by the given projection while
    /// maintaining the original order.
    ///
    /// - Parameter projection: A closure that transforms an element into the value to use for uniqueness.
    /// - Returns: An array with only the unique elements of this sequence.
    func uniqued<Subject: Hashable>(
        on projection: (Element) throws -> Subject
    ) rethrows -> [Element] {
        var seen: Set<Subject> = []
        var result: [Element] = []
        for element in self {
            if seen.insert(try projection(element)).inserted {
                result.append(element)
            }
        }
        return result
    }
}

// MARK: Compacting

public extension Sequence {
    /// Returns an array containing the non-nil elements of this sequence.
    ///
    /// - Returns: An array of the unwrapped elements.
    func compacted<Unwrapped>() -> [Unwrapped] where Element == Unwrapped? {
        compactMap { $0 }
    }
}

// MARK: Flattening

public extension Sequence where Element: Sequence {
    /// Returns a flattened array containing all elements from nested sequences.
    ///
    /// - Returns: An array containing all elements from nested sequences.
    func flattened() -> [Element.Element] {
        Array(joined())
    }
}

// MARK: Dictionary Building

public extension Sequence {
    /// Transforms each element to a key-value pair and builds a dictionary.
    ///
    /// - Parameter transform: A closure that transforms an element into a tuple of (Key, Value).
    /// - Returns: A dictionary containing all transformed key-value pairs.
    func mapDictionary<Key: Hashable, Value>(
        _ transform: (Element) throws -> (Key, Value)
    ) rethrows -> [Key: Value] {
        try reduce(into: [:]) { result, element in
            let (key, value) = try transform(element)
            result[key] = value
        }
    }

    /// Transforms each element to an optional key-value pair and builds a dictionary, skipping nil values.
    ///
    /// - Parameter transform: A closure that transforms an element into an optional tuple of (Key, Value).
    /// - Returns: A dictionary containing all non-nil transformed key-value pairs.
    func compactMapDictionary<Key: Hashable, Value>(
        _ transform: (Element) throws -> (Key, Value)?
    ) rethrows -> [Key: Value] {
        try reduce(into: [:]) { result, element in
            if let (key, value) = try transform(element) {
                result[key] = value
            }
        }
    }
}

// MARK: Keying

extension Sequence {

    /// Creates a dictionary from the elements of this sequence, keyed by the results of the given closure.
    ///
    /// - Parameter keyForValue: A closure that returns a key for each element.
    /// - Returns: A dictionary keyed by the results of `keyForValue`.
    public func keyed<Key>(
        by keyForValue: (Element) throws -> Key
    ) rethrows -> [Key: Element] {
        return try self.keyed(by: keyForValue, resolvingConflictsWith: { _, old, new in new })
    }

    /// Creates a dictionary from the elements of this sequence, keyed by the results of the given closure, resolving conflicts with the provided closure.
    ///
    /// - Parameters:
    ///   - keyForValue: A closure that returns a key for each element.
    ///   - resolve: A closure that resolves conflicts between duplicate keys.
    /// - Returns: A dictionary keyed by the results of `keyForValue`.
    public func keyed<Key>(
        by keyForValue: (Element) throws -> Key,
        resolvingConflictsWith resolve: (Key, Element, Element) throws -> Element
    ) rethrows -> [Key: Element] {
        var result = [Key: Element]()

        for element in self {
            let key = try keyForValue(element)

            if let oldValue = result.updateValue(element, forKey: key) {
                let valueToKeep = try resolve(key, oldValue, element)

                result[key] = valueToKeep
            }
        }

        return result
    }
}

// MARK: Grouping

extension Sequence {
    /// Groups elements of this sequence into a dictionary, keyed by the results of the given closure.
    ///
    /// - Parameter keyForValue: A closure that returns a key for each element.
    /// - Returns: A dictionary containing grouped elements.
    public func grouped<GroupKey>(by keyForValue: (Element) throws -> GroupKey) rethrows -> [GroupKey: [Element]] {
        try Dictionary(grouping: self, by: keyForValue)
    }
}
