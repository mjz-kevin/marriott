//
//  AsyncExclusiveReductionsSequence.swift
//  Common
//
//  Created by Paul Kim on 10/29/25.
//

import Foundation

/// An asynchronous sequence of applying a transform to the element of an asynchronous sequence
/// and the previously transformed result.
///
/// The sequence yields the accumulated results starting from an initial value,
/// applying the transform to combine each element with the accumulated result.
///
/// Example:
/// ```swift
/// let growingArrays = trips.reductions(into: []) { $0.append($1) }
/// // Yields: [trip1], [trip1, trip2], [trip1, trip2, trip3]
/// ```
public struct AsyncExclusiveReductionsSequence<Base: AsyncSequence, Element>: AsyncSequence {
    let base: Base
    let initial: Element
    let transform: @Sendable (inout Element, Base.Element) async -> Void

    init(_ base: Base, initial: Element, transform: @escaping @Sendable (inout Element, Base.Element) async -> Void) {
        self.base = base
        self.initial = initial
        self.transform = transform
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base.makeAsyncIterator(), initial: initial, transform: transform)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        var current: Element?
        let transform: @Sendable (inout Element, Base.Element) async -> Void

        init(_ iterator: Base.AsyncIterator, initial: Element, transform: @escaping @Sendable (inout Element, Base.Element) async -> Void) {
            self.iterator = iterator
            self.current = initial
            self.transform = transform
        }

        public mutating func next() async rethrows -> Element? {
            guard var result = current else { return nil }
            let value = try await iterator.next()
            guard let value = value else {
                current = nil
                return nil
            }
            await transform(&result, value)
            current = result
            return result
        }
    }
}

extension AsyncExclusiveReductionsSequence: Sendable where Base: Sendable, Element: Sendable {}

@available(*, unavailable)
extension AsyncExclusiveReductionsSequence.Iterator: Sendable {}

// MARK: - AsyncThrowingExclusiveReductionsSequence

/// An asynchronous sequence of applying an error-throwing transform to the element of an asynchronous
/// sequence and the previously transformed result.
public struct AsyncThrowingExclusiveReductionsSequence<Base: AsyncSequence, Element>: AsyncSequence {
    let base: Base
    let initial: Element
    let transform: @Sendable (inout Element, Base.Element) async throws -> Void

    init(_ base: Base, initial: Element, transform: @escaping @Sendable (inout Element, Base.Element) async throws -> Void) {
        self.base = base
        self.initial = initial
        self.transform = transform
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base.makeAsyncIterator(), initial: initial, transform: transform)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        var current: Element?
        let transform: @Sendable (inout Element, Base.Element) async throws -> Void

        init(_ iterator: Base.AsyncIterator, initial: Element, transform: @escaping @Sendable (inout Element, Base.Element) async throws -> Void) {
            self.iterator = iterator
            self.current = initial
            self.transform = transform
        }

        public mutating func next() async throws -> Element? {
            guard var result = current else { return nil }
            let value = try await iterator.next()
            guard let value = value else {
                current = nil
                return nil
            }
            try await transform(&result, value)
            current = result
            return result
        }
    }
}

extension AsyncThrowingExclusiveReductionsSequence: Sendable where Base: Sendable, Element: Sendable {}

@available(*, unavailable)
extension AsyncThrowingExclusiveReductionsSequence.Iterator: Sendable {}

