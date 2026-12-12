//
//  Collection+Utils.swift
//  Common
//
//  Created by Paul Kim on 10/23/25.
//

import Foundation

public extension Collection {

    /// Returns an array of subsequences, each containing up to the specified number of elements.
    ///
    /// - Parameter count: The maximum number of elements in each chunk. Must be greater than 0.
    /// - Returns: An array of subsequences.
    func chunks(ofCount count: Int) -> [SubSequence] {
        precondition(count > 0, "Chunk count must be greater than 0")

        var result: [SubSequence] = []
        var currentIndex = startIndex

        while currentIndex < endIndex {
            let nextIndex = index(currentIndex, offsetBy: count, limitedBy: endIndex) ?? endIndex
            result.append(self[currentIndex..<nextIndex])
            currentIndex = nextIndex
        }

        return result
    }

    /// Returns an array of subsequences chunked between elements where the predicate returns true.
    ///
    /// - Parameter belongInSameGroup: A predicate that returns `true` if the two elements should be in the same chunk.
    /// - Returns: An array of subsequences.
    func chunked(on belongInSameGroup: (Element, Element) throws -> Bool) rethrows -> [SubSequence] {
        guard !isEmpty else { return [] }

        var result: [SubSequence] = []
        var chunkStart = startIndex
        var previous = startIndex
        var current = index(after: startIndex)

        while current < endIndex {
            if try !belongInSameGroup(self[previous], self[current]) {
                result.append(self[chunkStart..<current])
                chunkStart = current
            }
            previous = current
            current = index(after: current)
        }

        result.append(self[chunkStart..<endIndex])
        return result
    }

    /// Returns an array of subsequences chunked by grouping elements that return the same value.
    ///
    /// - Parameter projection: A closure that returns a value used to group elements.
    /// - Returns: An array of subsequences.
    func chunked<Subject: Equatable>(by projection: (Element) throws -> Subject) rethrows -> [SubSequence] {
        guard !isEmpty else { return [] }

        var result: [SubSequence] = []
        var chunkStart = startIndex
        var current = index(after: startIndex)
        var currentValue = try projection(self[chunkStart])

        while current < endIndex {
            let newValue = try projection(self[current])
            if newValue != currentValue {
                result.append(self[chunkStart..<current])
                chunkStart = current
                currentValue = newValue
            }
            current = index(after: current)
        }

        result.append(self[chunkStart..<endIndex])
        return result
    }

}

// MARK: - Removing Elements

public extension RangeReplaceableCollection where Element: Hashable {

    /// Removes all elements found in the specified sequence while maintaining the original order
    /// of remaining elements.
    ///
    /// - Parameter other: A sequence whose elements should be removed.
    mutating func remove<S: Sequence>(contentsOf other: S) where S.Element == Element {
        let excluded = Set(other)
        removeAll { excluded.contains($0) }
    }

    /// Removes all occurrences of the specified element while maintaining the original order
    /// of remaining elements.
    ///
    /// - Parameter element: The element to remove.
    mutating func remove(_ element: Element) {
        removeAll { $0 == element }
    }

}
