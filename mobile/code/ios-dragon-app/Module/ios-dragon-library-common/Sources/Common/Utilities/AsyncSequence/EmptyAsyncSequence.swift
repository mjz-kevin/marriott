//
//  EmptyAsyncSequence.swift
//  Common
//
//  Created by Paul Kim on 10/25/25.
//

import Foundation

/// An asynchronous sequence that immediately finishes without producing any elements.
///
/// This is a Sendable empty sequence useful for error handling and placeholder scenarios
/// where you need an AsyncSequence that produces no values.
///
/// Example:
/// ```swift
/// for await value in EmptyAsyncSequence<Int>() {
///     // This loop body never executes
/// }
/// ```
@frozen
public struct EmptyAsyncSequence<Element>: AsyncSequence, Sendable {
    public typealias Element = Element

    /// Creates an empty asynchronous sequence.
    @inlinable
    public init() {}

    /// The iterator for an `EmptyAsyncSequence` instance.
    @frozen
    public struct Iterator: AsyncIteratorProtocol {
        @inlinable
        public init() {}

        @inlinable
        public mutating func next() async -> Element? {
            nil
        }
    }

    @inlinable
    public func makeAsyncIterator() -> Iterator {
        Iterator()
    }
}

@available(*, unavailable)
extension EmptyAsyncSequence.Iterator: Sendable {}
