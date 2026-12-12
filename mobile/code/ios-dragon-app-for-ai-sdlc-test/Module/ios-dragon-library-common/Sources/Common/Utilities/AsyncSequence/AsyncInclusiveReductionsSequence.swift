//
//  AsyncInclusiveReductionsSequence.swift
//  Common
//
//  Created by Paul Kim on 10/29/25.
//

import Foundation

/// An asynchronous sequence containing the accumulated results of combining the
/// elements of the asynchronous sequence using a given closure.
///
/// The first element of the base sequence is returned unchanged, and subsequent elements
/// are combined with the previous result using the transform closure.
///
/// Example:
/// ```swift
/// let runningTotal = [1, 2, 3, 4].async.reductions(+)
/// // Yields: 1, 3, 6, 10
/// ```
public struct AsyncInclusiveReductionsSequence<Base: AsyncSequence>: AsyncSequence {
    public typealias Element = Base.Element

    let base: Base
    let transform: @Sendable (Base.Element, Base.Element) async -> Base.Element

    init(_ base: Base, transform: @escaping @Sendable (Base.Element, Base.Element) async -> Base.Element) {
        self.base = base
        self.transform = transform
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base.makeAsyncIterator(), transform: transform)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        var element: Base.Element?
        let transform: @Sendable (Base.Element, Base.Element) async -> Base.Element

        init(_ iterator: Base.AsyncIterator, transform: @escaping @Sendable (Base.Element, Base.Element) async -> Base.Element) {
            self.iterator = iterator
            self.transform = transform
        }

        public mutating func next() async rethrows -> Base.Element? {
            guard let previous = element else {
                element = try await iterator.next()
                return element
            }
            guard let next = try await iterator.next() else { return nil }
            element = await transform(previous, next)
            return element
        }
    }
}

extension AsyncInclusiveReductionsSequence: Sendable where Base: Sendable, Base.Element: Sendable {}

@available(*, unavailable)
extension AsyncInclusiveReductionsSequence.Iterator: Sendable {}

// MARK: - AsyncThrowingInclusiveReductionsSequence

/// An asynchronous sequence containing the accumulated results of combining the
/// elements of the asynchronous sequence using an error-throwing closure.
public struct AsyncThrowingInclusiveReductionsSequence<Base: AsyncSequence>: AsyncSequence {
    public typealias Element = Base.Element

    let base: Base
    let transform: @Sendable (Base.Element, Base.Element) async throws -> Base.Element

    init(_ base: Base, transform: @escaping @Sendable (Base.Element, Base.Element) async throws -> Base.Element) {
        self.base = base
        self.transform = transform
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base.makeAsyncIterator(), transform: transform)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        var element: Base.Element?
        let transform: @Sendable (Base.Element, Base.Element) async throws -> Base.Element

        init(_ iterator: Base.AsyncIterator, transform: @escaping @Sendable (Base.Element, Base.Element) async throws -> Base.Element) {
            self.iterator = iterator
            self.transform = transform
        }

        public mutating func next() async throws -> Base.Element? {
            guard let previous = element else {
                element = try await iterator.next()
                return element
            }
            guard let next = try await iterator.next() else { return nil }
            element = try await transform(previous, next)
            return element
        }
    }
}

extension AsyncThrowingInclusiveReductionsSequence: Sendable where Base: Sendable, Base.Element: Sendable {}

@available(*, unavailable)
extension AsyncThrowingInclusiveReductionsSequence.Iterator: Sendable {}
